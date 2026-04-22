package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.config.TenantContext;
import com.project.rmtae.rmtask_automation_engine.domain.Workflow;
import com.project.rmtae.rmtask_automation_engine.domain.WorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;

    public WorkflowService(WorkflowRepository workflowRepository) {
        this.workflowRepository = workflowRepository;
    }

    @Transactional
    public Workflow create(String name, String webhookPath, String actionType, String actionTarget) {
        Workflow workflow = new Workflow();
        workflow.setTenantId(TenantContext.requireTenantId());
        workflow.setName(name);
        workflow.setWebhookPath(normalizeWebhookPath(webhookPath));
        workflow.setActionType(actionType);
        workflow.setActionTarget(actionTarget);
        workflow.setEnabled(true);
        return workflowRepository.save(workflow);
    }

    @Transactional(readOnly = true)
    public List<Workflow> listCurrentTenant() {
        return workflowRepository.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }

    @Transactional(readOnly = true)
    public List<Workflow> listByTenant(String tenantId) {
        return workflowRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    @Transactional(readOnly = true)
    public List<Workflow> findByWebhook(String tenantId, String webhookPath) {
        return workflowRepository.findByTenantIdAndWebhookPathAndEnabledTrue(tenantId, normalizeWebhookPath(webhookPath));
    }

    private String normalizeWebhookPath(String webhookPath) {
        return webhookPath.strip().replace(" ", "-").toLowerCase();
    }
}

