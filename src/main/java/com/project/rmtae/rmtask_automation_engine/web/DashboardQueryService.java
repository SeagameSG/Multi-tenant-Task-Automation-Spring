package com.project.rmtae.rmtask_automation_engine.web;

import com.project.rmtae.rmtask_automation_engine.config.TenantContext;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecord;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionStatus;
import com.project.rmtae.rmtask_automation_engine.domain.Workflow;
import com.project.rmtae.rmtask_automation_engine.service.ExecutionService;
import com.project.rmtae.rmtask_automation_engine.service.WorkflowService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardQueryService {

    private final WorkflowService workflowService;
    private final ExecutionService executionService;

    public DashboardQueryService(WorkflowService workflowService, ExecutionService executionService) {
        this.workflowService = workflowService;
        this.executionService = executionService;
    }

    public DashboardView buildCurrentTenantView() {
        String tenantId = TenantContext.requireTenantId();
        List<Workflow> workflows = workflowService.listByTenant(tenantId);
        List<ExecutionRecord> executions = executionService.listByTenant(tenantId);

        long queued = countByStatus(executions, ExecutionStatus.QUEUED);
        long running = countByStatus(executions, ExecutionStatus.RUNNING);
        long success = countByStatus(executions, ExecutionStatus.SUCCESS);
        long failed = countByStatus(executions, ExecutionStatus.FAILED);
        double failureRate = executions.isEmpty() ? 0.0 : (failed * 100.0) / executions.size();

        return new DashboardView(
            tenantId,
            workflows.size(),
            executions.size(),
            queued,
            running,
            success,
            failed,
            failureRate,
            workflows,
            executions);
    }

    private long countByStatus(List<ExecutionRecord> executions, ExecutionStatus status) {
        return executions.stream().filter(record -> record.getStatus() == status).count();
    }
}

