package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.domain.Workflow;

import java.util.Map;

public record TriggerRequest(String tenantId, Workflow workflow, Map<String, Object> payload) {
}

