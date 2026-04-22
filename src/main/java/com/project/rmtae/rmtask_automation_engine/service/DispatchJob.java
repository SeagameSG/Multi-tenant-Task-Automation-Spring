package com.project.rmtae.rmtask_automation_engine.service;

import java.util.Map;

public record DispatchJob(String tenantId,
                          Long workflowId,
                          String actionType,
                          String actionTarget,
                          String correlationId,
                          Map<String, Object> payload) {
}

