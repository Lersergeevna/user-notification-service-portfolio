package notificationservice.service;

import static notificationservice.dto.NotificationOperation.CREATED;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import notificationservice.exception.NotificationDeliveryException;

/**
 * Проверяет, что отправка email реально проходит через circuit breaker и отдаёт русскую ошибку.
 */
@ExtendWith(MockitoExtension.class)
class EmailNotificationCircuitBreakerTest {

    private static final String CIRCUIT_BREAKER_NAME = "mailSender";

    @Mock
    private JavaMailSender javaMailSender;

    @Mock
    private NotificationMessageFactory notificationMessageFactory;

    @Mock
    @SuppressWarnings("rawtypes")
    private CircuitBreakerFactory circuitBreakerFactory;

    @Mock
    private CircuitBreaker circuitBreaker;

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void send_shouldUseCircuitBreakerAndThrowRussianDeliveryExceptionWhenMailFails() {
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(notificationMessageFactory.build(CREATED))
                .thenReturn(new NotificationMessage("Тема", "Текст"));
        when(circuitBreakerFactory.create(CIRCUIT_BREAKER_NAME)).thenReturn(circuitBreaker);
        doThrow(new MailSendException("SMTP недоступен"))
                .when(javaMailSender)
                .send(any(MimeMessage.class));
        doAnswer(invocation -> {
            Supplier supplier = invocation.getArgument(0);
            Function fallback = invocation.getArgument(1);
            try {
                return supplier.get();
            } catch (Throwable ex) {
                return fallback.apply(ex);
            }
        }).when(circuitBreaker).run(any(Supplier.class), any(Function.class));

        EmailNotificationService service = new EmailNotificationService(
                javaMailSender,
                notificationMessageFactory,
                circuitBreakerFactory,
                "test-sender@example.com"
        );

        assertThatThrownBy(() -> service.send(new NotificationCommand("lera@example.com", CREATED)))
                .isInstanceOf(NotificationDeliveryException.class)
                .hasMessageContaining("Не удалось отправить email-уведомление");

        verify(circuitBreakerFactory).create(CIRCUIT_BREAKER_NAME);
    }
}
