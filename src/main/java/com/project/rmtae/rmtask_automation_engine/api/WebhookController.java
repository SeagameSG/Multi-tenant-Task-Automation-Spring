package com.project.rmtae.rmtask_automation_engine.api;

import com.project.rmtae.rmtask_automation_engine.service.WebhookIngestService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/webhooks")
public class WebhookController {

    private static final String WEBHOOK_SECRET_HEADER = "X-Webhook-Secret";

    private final WebhookIngestService webhookIngestService;
    private final String webhookSecret;

    public WebhookController(WebhookIngestService webhookIngestService,
                             @Value("${app.security.webhook-secret:}") String webhookSecret) {
        this.webhookIngestService = webhookIngestService;
        this.webhookSecret = webhookSecret;
    }

    @PostMapping("/{tenantId}/{webhookPath}")
    public ResponseEntity<Map<String, Object>> ingest(@PathVariable String tenantId,
                                                      @PathVariable String webhookPath,
                                                       @RequestHeader(value = WEBHOOK_SECRET_HEADER, required = false) String providedSecret,
                                                      @RequestBody(required = false) Map<String, Object> payload) {
        if (isUnauthorized(providedSecret)) {
            return ResponseEntity.status(401).body(Map.of(
                "error", "unauthorized_webhook",
                "message", "Invalid webhook secret"));
        }

        String normalizedTenant = tenantId.strip();
        String normalizedWebhookPath = webhookPath.strip();
        Map<String, Object> safePayload = payload == null ? Map.of() : payload;
        int accepted = webhookIngestService.ingest(normalizedTenant, normalizedWebhookPath, safePayload);
        return ResponseEntity.accepted().body(Map.of(
            "tenantId", normalizedTenant,
            "webhookPath", normalizedWebhookPath,
            "accepted", accepted));
    }

    private boolean isUnauthorized(String providedSecret) {
        if (!StringUtils.hasText(webhookSecret)) {
            return false;
        }
        return !webhookSecret.equals(providedSecret);
    }
}

