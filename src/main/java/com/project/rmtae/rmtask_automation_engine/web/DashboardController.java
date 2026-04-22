package com.project.rmtae.rmtask_automation_engine.web;

import com.project.rmtae.rmtask_automation_engine.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardQueryService dashboardQueryService;
    private final WorkflowService workflowService;

    public DashboardController(DashboardQueryService dashboardQueryService, WorkflowService workflowService) {
        this.dashboardQueryService = dashboardQueryService;
        this.workflowService = workflowService;
    }

    @GetMapping
    public String dashboard(@RequestParam(name = "created", defaultValue = "false") boolean created, Model model) {
        model.addAttribute("view", dashboardQueryService.buildCurrentTenantView());
        model.addAttribute("created", created);
        return "dashboard";
    }

    @GetMapping("/workflows/new")
    public String newWorkflowForm(Model model) {
        model.addAttribute("workflowForm", new WorkflowCreateForm());
        return "workflow-create";
    }

    @PostMapping("/workflows")
    public String createWorkflow(@Valid @ModelAttribute("workflowForm") WorkflowCreateForm workflowForm,
                                 BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "workflow-create";
        }

        workflowService.create(
            workflowForm.getName(),
            workflowForm.getWebhookPath(),
            workflowForm.getActionType(),
            workflowForm.getActionTarget());

        return "redirect:/dashboard?created=true";
    }
}

