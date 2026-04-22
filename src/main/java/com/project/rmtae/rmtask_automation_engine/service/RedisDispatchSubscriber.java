package com.project.rmtae.rmtask_automation_engine.service;

import tools.jackson.databind.json.JsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class RedisDispatchSubscriber implements MessageListener {

    private static final Logger logger = LoggerFactory.getLogger(RedisDispatchSubscriber.class);

    private final JsonMapper objectMapper;
    private final AutomationWorkerService automationWorkerService;

    public RedisDispatchSubscriber(JsonMapper objectMapper, AutomationWorkerService automationWorkerService) {
        this.objectMapper = objectMapper;
        this.automationWorkerService = automationWorkerService;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String raw = new String(message.getBody(), StandardCharsets.UTF_8);
            AutomationDispatchService.DispatchEnvelope envelope = objectMapper.readValue(raw, AutomationDispatchService.DispatchEnvelope.class);
            logger.info("redis_job_received executionId={} tenant={} workflowId={} correlationId={}",
                envelope.executionId(), envelope.job().tenantId(), envelope.job().workflowId(), envelope.job().correlationId());
            automationWorkerService.process(envelope.job(), envelope.executionId());
        } catch (Exception exception) {
            logger.error("Failed to consume redis dispatch message", exception);
        }
    }
}

