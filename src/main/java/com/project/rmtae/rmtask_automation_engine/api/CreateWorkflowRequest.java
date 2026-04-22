package com.project.rmtae.rmtask_automation_engine.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWorkflowRequest(
    @NotBlank @Size(max = 128) String name,
    @NotBlank @Size(max = 128) String webhookPath,
    @NotBlank @Size(max = 64) String actionType,
    @NotBlank @Size(max = 256) String actionTarget
) {
}

