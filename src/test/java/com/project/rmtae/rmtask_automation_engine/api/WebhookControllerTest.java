package com.project.rmtae.rmtask_automation_engine.api;

import com.project.rmtae.rmtask_automation_engine.service.WebhookIngestService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebhookControllerTest {

    @Mock
    private WebhookIngestService webhookIngestService;

    @Test
    void shouldAcceptWebhookWithPayload() {
        WebhookController controller = new WebhookController(webhookIngestService, "");
        when(webhookIngestService.ingest("tenant-a", "folder-a", Map.of("file", "report.csv"))).thenReturn(3);

        ResponseEntity<Map<String, Object>> response = controller.ingest("tenant-a", "folder-a", null, Map.of("file", "report.csv"));

        assertThat(response.getStatusCode().value()).isEqualTo(202);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("tenantId")).isEqualTo("tenant-a");
        assertThat(response.getBody().get("accepted")).isEqualTo(3);
        verify(webhookIngestService).ingest("tenant-a", "folder-a", Map.of("file", "report.csv"));
    }

    @Test
    void shouldUseEmptyPayloadWhenBodyMissing() {
        WebhookController controller = new WebhookController(webhookIngestService, "");
        when(webhookIngestService.ingest("tenant-a", "folder-a", Map.of())).thenReturn(1);

        ResponseEntity<Map<String, Object>> response = controller.ingest("tenant-a", "folder-a", null, null);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("accepted")).isEqualTo(1);
        verify(webhookIngestService).ingest("tenant-a", "folder-a", Map.of());
    }

    @Test
    void shouldRejectWebhookWhenSecretIsInvalid() {
        WebhookController controller = new WebhookController(webhookIngestService, "expected-secret");

        ResponseEntity<Map<String, Object>> response = controller.ingest("tenant-a", "folder-a", "wrong", Map.of("file", "report.csv"));

        assertThat(response.getStatusCode().value()).isEqualTo(401);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("error")).isEqualTo("unauthorized_webhook");
        verify(webhookIngestService, never()).ingest("tenant-a", "folder-a", Map.of("file", "report.csv"));
    }
}

