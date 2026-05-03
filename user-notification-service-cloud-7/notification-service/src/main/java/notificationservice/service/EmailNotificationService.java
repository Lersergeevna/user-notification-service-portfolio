package notificationservice.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import notificationservice.exception.NotificationDeliveryException;

/**
 * Канал отправки email-уведомлений пользователю.
 */
@Service
public class EmailNotificationService implements NotificationSender {
    private final JavaMailSender javaMailSender;
    private final NotificationMessageFactory notificationMessageFactory;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;
    private final String from;

    public EmailNotificationService(JavaMailSender javaMailSender,
                                    NotificationMessageFactory notificationMessageFactory,
                                    CircuitBreakerFactory<?, ?> circuitBreakerFactory,
                                    @Value("${app.mail.from}") String from) {
        this.javaMailSender = javaMailSender;
        this.notificationMessageFactory = notificationMessageFactory;
        this.circuitBreakerFactory = circuitBreakerFactory;
        this.from = from;
    }

    /**
     * Проверяет, можно ли отправить уведомление по электронной почте.
     *
     * @param command команда отправки уведомления
     * @return {@code true}, если в команде есть email и операция
     */
    @Override
    public boolean supports(NotificationCommand command) {
        return command.email() != null
                && !command.email().isBlank()
                && command.operation() != null;
    }

    /**
     * Формирует и отправляет email-уведомление.
     *
     * @param command команда отправки уведомления
     */
    @Override
    public void send(NotificationCommand command) {
        NotificationMessage notificationMessage = notificationMessageFactory.build(command.operation());
        MimeMessage mailMessage = buildMailMessage(command.email(), notificationMessage);

        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("mailSender");
        circuitBreaker.run(
                () -> {
                    javaMailSender.send(mailMessage);
                    return null;
                },
                this::handleEmailFallback
        );
    }

    private MimeMessage buildMailMessage(String email, NotificationMessage notificationMessage) {
        try {
            MimeMessage mailMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mailMessage, false, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(email);
            helper.setSubject(notificationMessage.subject());
            helper.setText(notificationMessage.body(), false);
            return mailMessage;
        } catch (MessagingException ex) {
            throw new NotificationDeliveryException("Не удалось сформировать email-уведомление.", ex);
        }
    }

    private Void handleEmailFallback(Throwable ex) {
        Throwable cause = ex instanceof MailException ? ex : ex.getCause();
        String message = "Не удалось отправить email-уведомление. Сработал circuit breaker mailSender.";
        throw new NotificationDeliveryException(message, cause == null ? ex : cause);
    }
}
