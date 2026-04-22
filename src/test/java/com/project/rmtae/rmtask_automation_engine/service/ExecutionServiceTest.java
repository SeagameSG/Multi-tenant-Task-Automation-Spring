package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.config.TenantContext;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecord;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionRecordRepository;
import com.project.rmtae.rmtask_automation_engine.domain.ExecutionStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExecutionServiceTest {

    @Mock
    private ExecutionRecordRepository repository;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldMarkRunningOnlyWhenExecutionIsQueued() {
        ExecutionService service = new ExecutionService(repository, JsonMapper.builder().build());
        when(repository.transitionStatus(eq(11L), eq(ExecutionStatus.QUEUED), eq(ExecutionStatus.RUNNING), eq(null), eq(null)))
            .thenReturn(1);

        boolean moved = service.markRunning(11L);

        assertThat(moved).isTrue();
    }

    @Test
    void shouldFallbackToQueuedWhenFailingExecution() {
        ExecutionService service = new ExecutionService(repository, JsonMapper.builder().build());
        when(repository.transitionStatus(eq(44L), eq(ExecutionStatus.RUNNING), eq(ExecutionStatus.FAILED), any(Instant.class), eq("boom")))
            .thenReturn(0);
        when(repository.transitionStatus(eq(44L), eq(ExecutionStatus.QUEUED), eq(ExecutionStatus.FAILED), any(Instant.class), eq("boom")))
            .thenReturn(1);

        boolean failed = service.markFailed(44L, "boom");

        assertThat(failed).isTrue();
    }

    @Test
    void shouldSerializePayloadWhenQueued() {
        ExecutionService service = new ExecutionService(repository, JsonMapper.builder().build());
        ExecutionRecord saved = new ExecutionRecord();
        when(repository.save(any(ExecutionRecord.class))).thenReturn(saved);

        service.createQueued("tenant-a", 9L, Map.of("file", "report.csv"));

        verify(repository).save(any(ExecutionRecord.class));
    }
}

