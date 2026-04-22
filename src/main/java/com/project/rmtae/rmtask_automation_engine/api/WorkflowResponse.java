package com.project.rmtae.rmtask_automation_engine.api;

import com.project.rmtae.rmtask_automation_engine.domain.Workflow;

import java.time.Instant;

public record WorkflowResponse(
    Long id,
    String name,
    String webhookPath,
    String actionType,
    String actionTarget,
    boolean enabled,
    Instant createdAt
) {
    public static WorkflowResponse from(Workflow workflow) {
        return new WorkflowResponse(
            workflow.getId(),
            workflow.getName(),
            workflow.getWebhookPath(),
            workflow.getActionType(),
            workflow.getActionTarget(),
            workflow.isEnabled(),
            workflow.getCreatedAt());
    }
}

