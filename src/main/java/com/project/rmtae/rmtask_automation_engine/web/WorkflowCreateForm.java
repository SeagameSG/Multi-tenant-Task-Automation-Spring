package com.project.rmtae.rmtask_automation_engine.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class WorkflowCreateForm {

    @NotBlank(message = "Name is required")
    @Size(max = 128, message = "Name must be at most 128 characters")
    private String name;

    @NotBlank(message = "Webhook path is required")
    @Size(max = 128, message = "Webhook path must be at most 128 characters")
    private String webhookPath;

    @NotBlank(message = "Action type is required")
    @Size(max = 64, message = "Action type must be at most 64 characters")
    private String actionType = "EMAIL";

    @NotBlank(message = "Action target is required")
    @Size(max = 256, message = "Action target must be at most 256 characters")
    private String actionTarget;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWebhookPath() {
        return webhookPath;
    }

    public void setWebhookPath(String webhookPath) {
        this.webhookPath = webhookPath;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getActionTarget() {
        return actionTarget;
    }

    public void setActionTarget(String actionTarget) {
        this.actionTarget = actionTarget;
    }
}

