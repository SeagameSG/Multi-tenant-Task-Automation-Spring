package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.domain.Workflow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class WebhookIngestService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookIngestService.class);

    private final WorkflowService workflowService;
    private final MessageChannel triggerInputChannel;
    private final int maxFanOutPerTrigger;

    public WebhookIngestService(WorkflowService workflowService,
                                MessageChannel triggerInputChannel,
                                @Value("${app.dispatch.max-fan-out-per-trigger:200}") int maxFanOutPerTrigger) {
        this.workflowService = workflowService;
        this.triggerInputChannel = triggerInputChannel;
        this.maxFanOutPerTrigger = maxFanOutPerTrigger;
    }

    public int ingest(String tenantId, String webhookPath, Map<String, Object> payload) {
        List<Workflow> workflows = workflowService.findByWebhook(tenantId, webhookPath);
        int accepted = Math.min(workflows.size(), maxFanOutPerTrigger);
        if (workflows.size() > maxFanOutPerTrigger) {
            logger.warn("fanout_capped tenant={} webhookPath={} requested={} accepted={}",
                tenantId, webhookPath, workflows.size(), accepted);
        }

        workflows.stream().limit(accepted).forEach(workflow -> triggerInputChannel.send(MessageBuilder
            .withPayload(new TriggerRequest(tenantId, workflow, payload))
            .build()));
        logger.info("webhook_ingested tenant={} webhookPath={} accepted={}", tenantId, webhookPath, accepted);
        return accepted;
    }
}

