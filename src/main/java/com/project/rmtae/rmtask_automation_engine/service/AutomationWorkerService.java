package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.config.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AutomationWorkerService {

    private static final Logger logger = LoggerFactory.getLogger(AutomationWorkerService.class);

    private final ExecutionService executionService;

    public AutomationWorkerService(ExecutionService executionService) {
        this.executionService = executionService;
    }

    @Async("automationExecutor")
    public void process(DispatchJob job, Long executionId) {
        try {
            TenantContext.setTenantId(job.tenantId());
            if (!executionService.markRunning(executionId)) {
                logger.info("skip_duplicate executionId={} tenant={} workflowId={}", executionId, job.tenantId(), job.workflowId());
                return;
            }

            // First action template: send email notification (simulated by structured logs).
            logger.info("email_action executionId={} tenant={} workflowId={} correlationId={} target={} payloadKeys={}",
                executionId, job.tenantId(), job.workflowId(), job.correlationId(), job.actionTarget(), job.payload().keySet());

            executionService.markSuccess(executionId);
        } catch (Exception exception) {
            executionService.markFailed(executionId, exception.getMessage());
            throw exception;
        } finally {
            TenantContext.clear();
        }
    }
}

