package com.project.rmtae.rmtask_automation_engine.api;

import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecord;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionStatus;
import com.project.rmtae.rmtask_automation_engine.service.ExecutionService;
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
class ExecutionControllerTest {

    @Mock
    private ExecutionService executionService;

    @Test
    void shouldListCurrentTenantExecutions() {
        ExecutionController controller = new ExecutionController(executionService);
        when(executionService.listCurrentTenant()).thenReturn(List.of(
            execution(41L, 1001L, ExecutionStatus.SUCCESS),
            execution(42L, 1002L, ExecutionStatus.FAILED)));

        ResponseEntity<List<ExecutionResponse>> response = controller.list();

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(2);
        assertThat(response.getBody().getFirst().id()).isEqualTo(41L);
        assertThat(response.getBody().get(1).status()).isEqualTo(ExecutionStatus.FAILED);
        verify(executionService).listCurrentTenant();
    }

    private ExecutionRecord execution(Long id, Long workflowId, ExecutionStatus status) {
        ExecutionRecord record = new ExecutionRecord();
        record.setTenantId("tenant-a");
        record.setWorkflowId(workflowId);
        record.setStatus(status);
        record.setPayloadJson("{}");
        setId(record, id);
        return record;
    }

    private void setId(ExecutionRecord record, Long id) {
        try {
            var field = ExecutionRecord.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(record, id);
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}

