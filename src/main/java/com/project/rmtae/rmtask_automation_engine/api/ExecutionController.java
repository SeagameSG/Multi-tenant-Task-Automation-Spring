package com.project.rmtae.rmtask_automation_engine.api;

import com.project.rmtae.rmtask_automation_engine.service.ExecutionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/executions")
public class ExecutionController {

    private final ExecutionService executionService;

    public ExecutionController(ExecutionService executionService) {
        this.executionService = executionService;
    }

    @GetMapping
    public ResponseEntity<List<ExecutionResponse>> list() {
        return ResponseEntity.ok(executionService.listCurrentTenant()
            .stream()
            .map(ExecutionResponse::from)
            .toList());
    }
}

