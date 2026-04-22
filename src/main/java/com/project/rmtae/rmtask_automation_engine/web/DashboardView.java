package com.project.rmtae.rmtask_automation_engine.web;

import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecord;
import com.project.rmtae.rmtask_automation_engine.domain.Workflow;

import java.util.List;

public record DashboardView(String tenantId,
                            int workflowCount,
                            int recentExecutions,
                            long queuedCount,
                            long runningCount,
                            long successCount,
                            long failedCount,
                            double failureRatePercent,
                            List<Workflow> workflows,
                            List<ExecutionRecord> executions) {
}

