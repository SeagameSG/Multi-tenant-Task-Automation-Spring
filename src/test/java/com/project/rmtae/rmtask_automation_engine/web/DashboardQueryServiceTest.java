package com.project.rmtae.rmtask_automation_engine.web;

import com.project.rmtae.rmtask_automation_engine.config.TenantContext;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecord;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionStatus;
import com.project.rmtae.rmtask_automation_engine.domain.Workflow;
import com.project.rmtae.rmtask_automation_engine.service.ExecutionService;
import com.project.rmtae.rmtask_automation_engine.service.WorkflowService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardQueryServiceTest {

    @Mock
    private WorkflowService workflowService;

    @Mock
    private ExecutionService executionService;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldBuildTenantScopedDashboardView() {
        DashboardQueryService service = new DashboardQueryService(workflowService, executionService);
        TenantContext.setTenantId("tenant-a");

        when(workflowService.listByTenant("tenant-a")).thenReturn(List.of(workflow(), workflow()));
        when(executionService.listByTenant("tenant-a")).thenReturn(List.of(
            execution(ExecutionStatus.SUCCESS),
            execution(ExecutionStatus.FAILED),
            execution(ExecutionStatus.RUNNING)));

        DashboardView view = service.buildCurrentTenantView();

        assertThat(view.tenantId()).isEqualTo("tenant-a");
        assertThat(view.workflowCount()).isEqualTo(2);
        assertThat(view.recentExecutions()).isEqualTo(3);
        assertThat(view.successCount()).isEqualTo(1);
        assertThat(view.failedCount()).isEqualTo(1);
        assertThat(view.runningCount()).isEqualTo(1);
        assertThat(view.failureRatePercent()).isCloseTo(33.33, org.assertj.core.data.Offset.offset(0.01));
    }

    private Workflow workflow() {
        Workflow workflow = new Workflow();
        workflow.setTenantId("tenant-a");
        workflow.setName("Notify");
        workflow.setWebhookPath("folder-a");
        workflow.setActionType("EMAIL");
        workflow.setActionTarget("ops@example.com");
        return workflow;
    }

    private ExecutionRecord execution(ExecutionStatus status) {
        ExecutionRecord record = new ExecutionRecord();
        record.setTenantId("tenant-a");
        record.setWorkflowId(1L);
        record.setStatus(status);
        record.setPayloadJson("{}");
        return record;
    }
}


