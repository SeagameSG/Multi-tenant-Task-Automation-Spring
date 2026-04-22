package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecord;
import com.project.rmtae.rmtask_automation_engine.domain.Workflow;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutomationDispatchServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ExecutionService executionService;

    @Mock
    private AutomationWorkerService workerService;

    @Test
    void shouldPublishToRedisWhenEnabled() {
        AutomationDispatchService service = new AutomationDispatchService(
            redisTemplate,
            JsonMapper.builder().build(),
            executionService,
            workerService,
            new SimpleMeterRegistry(),
            true,
            "automation.jobs");

        ExecutionRecord record = new ExecutionRecord();
        setId(record, 100L);
        when(executionService.createQueued(anyString(), anyLong(), any())).thenReturn(record);

        service.dispatch(new TriggerRequest("tenant-a", workflow(1L), Map.of("file", "a.csv")));

        verify(redisTemplate).convertAndSend(anyString(), anyString());
        verify(workerService, never()).process(any(), anyLong());
    }

    @Test
    void shouldFallbackToLocalWorkerWhenRedisPublishFails() {
        AutomationDispatchService service = new AutomationDispatchService(
            redisTemplate,
            JsonMapper.builder().build(),
            executionService,
            workerService,
            new SimpleMeterRegistry(),
            true,
            "automation.jobs");

        ExecutionRecord record = new ExecutionRecord();
        setId(record, 101L);
        when(executionService.createQueued(anyString(), anyLong(), any())).thenReturn(record);
        when(redisTemplate.convertAndSend(anyString(), anyString())).thenThrow(new RuntimeException("redis down"));

        service.dispatch(new TriggerRequest("tenant-a", workflow(2L), Map.of("file", "b.csv")));

        verify(workerService).process(any(), eq(101L));
    }

    private Workflow workflow(Long id) {
        Workflow workflow = new Workflow();
        workflow.setTenantId("tenant-a");
        workflow.setName("File notify");
        workflow.setWebhookPath("folder-a");
        workflow.setActionType("EMAIL");
        workflow.setActionTarget("ops@example.com");
        setId(workflow, id);
        return workflow;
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


