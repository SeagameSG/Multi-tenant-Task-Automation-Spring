package com.project.rmtae.rmtask_automation_engine.api;

import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecord;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionStatus;

import java.time.Instant;

public record ExecutionResponse(
    Long id,
    Long workflowId,
    ExecutionStatus status,
    String payloadJson,
    String errorMessage,
    Instant createdAt,
    Instant finishedAt
) {
    public static ExecutionResponse from(ExecutionRecord execution) {
        return new ExecutionResponse(
            execution.getId(),
            execution.getWorkflowId(),
            execution.getStatus(),
            execution.getPayloadJson(),
            execution.getErrorMessage(),
            execution.getCreatedAt(),
            execution.getFinishedAt());
    }
}

