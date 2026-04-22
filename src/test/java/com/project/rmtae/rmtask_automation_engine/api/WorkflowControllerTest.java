package com.project.rmtae.rmtask_automation_engine.api;

import com.project.rmtae.rmtask_automation_engine.domain.Workflow;
import com.project.rmtae.rmtask_automation_engine.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkflowControllerTest {

    @Mock
    private WorkflowService workflowService;

    @Test
    void shouldCreateWorkflow() {
        WorkflowController controller = new WorkflowController(workflowService);
        CreateWorkflowRequest request = new CreateWorkflowRequest("Notify", "Folder A", "EMAIL", "ops@example.com");
        Workflow workflow = workflow(21L, "Notify", "folder-a", "EMAIL", "ops@example.com", true);
        when(workflowService.create("Notify", "Folder A", "EMAIL", "ops@example.com")).thenReturn(workflow);

        ResponseEntity<WorkflowResponse> response = controller.create(request);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(21L);
        assertThat(response.getBody().webhookPath()).isEqualTo("folder-a");
        verify(workflowService).create("Notify", "Folder A", "EMAIL", "ops@example.com");
    }

    @Test
    void shouldListCurrentTenantWorkflows() {
        WorkflowController controller = new WorkflowController(workflowService);
        when(workflowService.listCurrentTenant()).thenReturn(List.of(
            workflow(11L, "A", "path-a", "EMAIL", "a@example.com", true),
            workflow(12L, "B", "path-b", "EMAIL", "b@example.com", false)));

        ResponseEntity<List<WorkflowResponse>> response = controller.list();

        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().getFirst().id()).isEqualTo(11L);
        assertThat(response.getBody().get(1).enabled()).isFalse();
        verify(workflowService).listCurrentTenant();
    }

    private Workflow workflow(Long id, String name, String webhookPath, String actionType, String actionTarget, boolean enabled) {
        Workflow workflow = new Workflow();
        workflow.setTenantId("tenant-a");
        workflow.setName(name);
        workflow.setWebhookPath(webhookPath);
        workflow.setActionType(actionType);
        workflow.setActionTarget(actionTarget);
        workflow.setEnabled(enabled);
        setId(workflow, id);
        return workflow;
    }

    private void setId(Workflow workflow, Long id) {
        try {
            var field = Workflow.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(workflow, id);
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}

