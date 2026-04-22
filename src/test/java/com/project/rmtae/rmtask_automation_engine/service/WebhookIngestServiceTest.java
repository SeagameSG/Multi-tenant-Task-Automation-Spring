package com.project.rmtae.rmtask_automation_engine.service;

import com.project.rmtae.rmtask_automation_engine.domain.Workflow;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.MessageChannel;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebhookIngestServiceTest {

    @Mock
    private WorkflowService workflowService;

    @Mock
    private MessageChannel triggerInputChannel;

    @Test
    void shouldCapFanOutWhenTooManyWorkflowsMatch() {
        WebhookIngestService service = new WebhookIngestService(workflowService, triggerInputChannel, 2);
        when(workflowService.findByWebhook("tenant-a", "folder-a")).thenReturn(List.of(
            workflow(1L), workflow(2L), workflow(3L)));
        when(triggerInputChannel.send(any())).thenReturn(true);

        int accepted = service.ingest("tenant-a", "folder-a", Map.of("file", "report.csv"));

        assertThat(accepted).isEqualTo(2);
        verify(workflowService).findByWebhook("tenant-a", "folder-a");
        verify(triggerInputChannel, times(2)).send(any());
    }

    @Test
    void shouldDispatchAllWhenBelowFanOutLimit() {
        WebhookIngestService service = new WebhookIngestService(workflowService, triggerInputChannel, 5);
        when(workflowService.findByWebhook("tenant-b", "folder-b")).thenReturn(List.of(workflow(11L)));
        when(triggerInputChannel.send(any())).thenReturn(true);

        int accepted = service.ingest("tenant-b", "folder-b", Map.of("x", "1"));

        assertThat(accepted).isEqualTo(1);
        verify(workflowService).findByWebhook(eq("tenant-b"), eq("folder-b"));
        verify(triggerInputChannel, times(1)).send(any());
    }

    private Workflow workflow(Long id) {
        Workflow workflow = new Workflow();
        workflow.setTenantId("tenant-a");
        workflow.setName("Notify");
        workflow.setWebhookPath("folder-a");
        workflow.setActionType("EMAIL");
        workflow.setActionTarget("ops@example.com");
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

