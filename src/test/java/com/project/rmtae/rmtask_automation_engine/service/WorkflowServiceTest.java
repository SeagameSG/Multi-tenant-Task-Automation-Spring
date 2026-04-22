package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.config.TenantContext;
import com.project.rmtae.rmtask_automation_engine.domain.WorkflowRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class WorkflowServiceTest {

    @Mock
    private WorkflowRepository workflowRepository;

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldScopeListByCurrentTenant() {
        TenantContext.setTenantId("tenant-a");
        WorkflowService service = new WorkflowService(workflowRepository);

        service.listCurrentTenant();

        verify(workflowRepository).findByTenantIdOrderByCreatedAtDesc("tenant-a");
    }

    @Test
    void shouldNormalizeWebhookPathForTenantLookup() {
        WorkflowService service = new WorkflowService(workflowRepository);

        service.findByWebhook("tenant-a", "Folder A");

        ArgumentCaptor<String> pathCaptor = ArgumentCaptor.forClass(String.class);
        verify(workflowRepository).findByTenantIdAndWebhookPathAndEnabledTrue(org.mockito.ArgumentMatchers.eq("tenant-a"), pathCaptor.capture());
        assertThat(pathCaptor.getValue()).isEqualTo("folder-a");
    }
}

