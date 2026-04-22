package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.config.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutomationWorkerServiceTest {

    @Mock
    private ExecutionService executionService;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldSkipWhenExecutionAlreadyClaimed() {
        AutomationWorkerService service = new AutomationWorkerService(executionService);
        DispatchJob job = new DispatchJob("tenant-a", 10L, "EMAIL", "ops@example.com", "corr-1", Map.of("k", "v"));
        when(executionService.markRunning(15L)).thenReturn(false);

        service.process(job, 15L);

        verify(executionService, never()).markSuccess(15L);
        verify(executionService, never()).markFailed(anyLong(), anyString());
        assertThat(TenantContext.getTenantId()).isEmpty();
    }

    @Test
    void shouldMarkFailedWhenWorkerThrows() {
        AutomationWorkerService service = new AutomationWorkerService(executionService);
        DispatchJob job = new DispatchJob("tenant-a", 10L, "EMAIL", "ops@example.com", "corr-2", Map.of("k", "v"));
        when(executionService.markRunning(16L)).thenReturn(true);
        when(executionService.markSuccess(16L)).thenThrow(new IllegalStateException("db-fail"));

        assertThatThrownBy(() -> service.process(job, 16L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("db-fail");

        verify(executionService).markFailed(16L, "db-fail");
        assertThat(TenantContext.getTenantId()).isEmpty();
    }
}


