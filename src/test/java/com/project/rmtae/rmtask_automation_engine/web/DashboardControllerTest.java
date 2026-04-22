package com.project.rmtae.rmtask_automation_engine.web;

import com.project.rmtae.rmtask_automation_engine.service.WorkflowService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private DashboardQueryService dashboardQueryService;

    @Mock
    private WorkflowService workflowService;

    @Test
    void shouldRenderDashboardTemplate() {
        DashboardController controller = new DashboardController(dashboardQueryService, workflowService);
        Model model = new ExtendedModelMap();
        DashboardView view = new DashboardView("tenant-a", 1, 1, 0, 0, 1, 0, 0.0, List.of(), List.of());
        when(dashboardQueryService.buildCurrentTenantView()).thenReturn(view);

        String template = controller.dashboard(true, model);

        assertThat(template).isEqualTo("dashboard");
        assertThat(model.getAttribute("view")).isEqualTo(view);
        assertThat(model.getAttribute("created")).isEqualTo(true);
        verify(dashboardQueryService).buildCurrentTenantView();
    }

    @Test
    void shouldRenderWorkflowCreateTemplate() {
        DashboardController controller = new DashboardController(dashboardQueryService, workflowService);
        Model model = new ExtendedModelMap();

        String template = controller.newWorkflowForm(model);

        assertThat(template).isEqualTo("workflow-create");
        assertThat(model.getAttribute("workflowForm")).isInstanceOf(WorkflowCreateForm.class);
    }

    @Test
    void shouldCreateWorkflowFromForm() {
        DashboardController controller = new DashboardController(dashboardQueryService, workflowService);
        WorkflowCreateForm form = new WorkflowCreateForm();
        form.setName("Notify");
        form.setWebhookPath("Folder A");
        form.setActionType("EMAIL");
        form.setActionTarget("ops@example.com");
        BindingResult bindingResult = new BeanPropertyBindingResult(form, "workflowForm");

        String view = controller.createWorkflow(form, bindingResult);

        assertThat(view).isEqualTo("redirect:/dashboard?created=true");
        verify(workflowService).create("Notify", "Folder A", "EMAIL", "ops@example.com");
    }

    @Test
    void shouldReturnFormWhenValidationFails() {
        DashboardController controller = new DashboardController(dashboardQueryService, workflowService);
        WorkflowCreateForm form = new WorkflowCreateForm();
        BindingResult bindingResult = new BeanPropertyBindingResult(form, "workflowForm");
        bindingResult.rejectValue("name", "NotBlank", "Name is required");

        String view = controller.createWorkflow(form, bindingResult);

        assertThat(view).isEqualTo("workflow-create");
        verify(workflowService, never()).create(anyString(), anyString(), anyString(), anyString());
    }
}

