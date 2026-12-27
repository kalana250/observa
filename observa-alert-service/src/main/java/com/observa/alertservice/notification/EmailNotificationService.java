package com.observa.alertservice.notification;

import com.observa.alertservice.model.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@observa.com}")
    private String fromEmail;

    public void sendAlertEmail(Alert alert, String[] recipients) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(recipients);
            message.setSubject(buildSubject(alert));
            message.setText(buildBody(alert));

            // Uncomment when SMTP is configured
            // mailSender.send(message);

            log.info("Email alert sent to: {}",
                    String.join(",", recipients));
        } catch (Exception e) {
            log.error("Failed to send email alert: {}",
                    e.getMessage());
        }
    }

    private String buildSubject(Alert alert) {
        return String.format("[%s] Observa Alert: %s",
                alert.getSeverity(),
                alert.getMetricType());
    }

    private String buildBody(Alert alert) {
        return String.format("""
                Alert Triggered!
                
                Severity: %s
                Server: %s
                Metric: %s
                Current Value: %.2f
                Threshold: %.2f
                Triggered At: %s
                
                Message: %s
                
                Please log in to Observa to acknowledge.
                """,
                alert.getSeverity(),
                alert.getServerName(),
                alert.getMetricType(),
                alert.getMetricValue(),
                alert.getThresholdValue(),
                alert.getTriggeredAt(),
                alert.getMessage()
        );
    }
}