package com.observa.alertservice.notification;

import com.observa.alertservice.model.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SlackNotificationService {

    @Value("${notification.slack.webhook-url:}")
    private String webhookUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendAlertToSlack(Alert alert) {
        if (webhookUrl == null || webhookUrl.isEmpty() ||
                webhookUrl.contains("your-webhook")) {
            log.warn("Slack webhook not configured");
            return;
        }

        try {
            Map<String, Object> payload = buildSlackPayload(alert);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request =
                    new HttpEntity<>(payload, headers);

            restTemplate.postForObject(webhookUrl, request,
                    String.class);

            log.info("Slack alert sent for: {}",
                    alert.getMetricType());
        } catch (Exception e) {
            log.error("Failed to send Slack alert: {}",
                    e.getMessage());
        }
    }

    private Map<String, Object> buildSlackPayload(Alert alert) {
        String emoji = switch (alert.getSeverity()) {
            case CRITICAL -> "🔴";
            case WARNING -> "🟡";
            case INFO -> "🔵";
        };

        String text = String.format("""
                %s *Observa Alert: %s*
                
                *Severity:* %s
                *Server:* %s
                *Metric:* %s
                *Current Value:* %.2f
                *Threshold:* %.2f
                *Triggered:* %s
                
                _%s_
                """,
                emoji,
                alert.getMetricType(),
                alert.getSeverity(),
                alert.getServerName(),
                alert.getMetricType(),
                alert.getMetricValue(),
                alert.getThresholdValue(),
                alert.getTriggeredAt(),
                alert.getMessage()
        );

        Map<String, Object> payload = new HashMap<>();
        payload.put("text", text);
        return payload;
    }
}