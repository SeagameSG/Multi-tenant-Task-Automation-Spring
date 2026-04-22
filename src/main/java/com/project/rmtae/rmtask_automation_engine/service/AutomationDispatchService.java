package com.project.rmtae.rmtask_automation_engine.service;

import tools.jackson.databind.json.JsonMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class AutomationDispatchService {

    private static final Logger logger = LoggerFactory.getLogger(AutomationDispatchService.class);

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper objectMapper;
    private final ExecutionService executionService;
    private final AutomationWorkerService automationWorkerService;
    private final boolean redisEnabled;
    private final String redisTopic;
    private final Counter dispatchCounter;
    private final Counter redisPublishCounter;
    private final Counter localFallbackCounter;

    public AutomationDispatchService(StringRedisTemplate redisTemplate,
                                     JsonMapper objectMapper,
                                     ExecutionService executionService,
                                     AutomationWorkerService automationWorkerService,
                                     MeterRegistry meterRegistry,
                                     @Value("${app.dispatch.redis-enabled:true}") boolean redisEnabled,
                                     @Value("${app.dispatch.redis-topic:automation.jobs}") String redisTopic) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.executionService = executionService;
        this.automationWorkerService = automationWorkerService;
        this.redisEnabled = redisEnabled;
        this.redisTopic = redisTopic;
        this.dispatchCounter = meterRegistry.counter("automation.dispatch.total");
        this.redisPublishCounter = meterRegistry.counter("automation.dispatch.redis.publish");
        this.localFallbackCounter = meterRegistry.counter("automation.dispatch.local.fallback");
    }

    public void dispatch(TriggerRequest request) {
        String correlationId = UUID.randomUUID().toString();
        DispatchJob job = new DispatchJob(
            request.tenantId(),
            request.workflow().getId(),
            request.workflow().getActionType(),
            request.workflow().getActionTarget(),
            correlationId,
            request.payload());

        dispatchCounter.increment();

        Long executionId = executionService.createQueued(job.tenantId(), job.workflowId(), job.payload()).getId();

        if (redisEnabled) {
            try {
                redisTemplate.convertAndSend(redisTopic, writeJob(job, executionId));
                redisPublishCounter.increment();
                logger.info("dispatch_published executionId={} tenant={} workflowId={} correlationId={} transport=redis",
                    executionId, job.tenantId(), job.workflowId(), job.correlationId());
                return;
            } catch (Exception exception) {
                logger.warn("dispatch_fallback executionId={} tenant={} workflowId={} correlationId={} reason={}",
                    executionId, job.tenantId(), job.workflowId(), job.correlationId(), exception.getMessage());
            }
        }

        localFallbackCounter.increment();
        automationWorkerService.process(job, executionId);
    }

    private String writeJob(DispatchJob job, Long executionId) {
        try {
            return objectMapper.writeValueAsString(new DispatchEnvelope(executionId, Instant.now(), job));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Unable to serialize dispatch job", exception);
        }
    }

    public record DispatchEnvelope(Long executionId, Instant enqueuedAt, DispatchJob job) {
    }
}

