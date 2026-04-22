package com.project.rmtae.rmtask_automation_engine.api;

import com.project.rmtae.rmtask_automation_engine.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping
    public ResponseEntity<WorkflowResponse> create(@Valid @RequestBody CreateWorkflowRequest request) {
        return ResponseEntity.ok(WorkflowResponse.from(workflowService.create(
            request.name(),
            request.webhookPath(),
            request.actionType(),
            request.actionTarget())));
    }

    @GetMapping
    public ResponseEntity<List<WorkflowResponse>> list() {
        return ResponseEntity.ok(workflowService.listCurrentTenant()
            .stream()
            .map(WorkflowResponse::from)
            .toList());
    }
}

