package notificationservice.kafka;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.mail.internet.MimeMessage;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

import notificationservice.support.AbstractGreenMailIntegrationTest;
import notificationservice.support.NotificationTestConstants;
import notificationservice.support.NotificationTestRequests;

/**
 * Интеграционный тест идемпотентности обработки Kafka-сообщений.
 */
@SpringBootTest(properties = "spring.kafka.consumer.group-id=kafka-idempotency-test-group")
@ActiveProfiles("test")
@EmbeddedKafka(partitions = 1, topics = NotificationTestConstants.USER_NOTIFICATIONS_TOPIC)
class KafkaNotificationIdempotencyIntegrationTest extends AbstractGreenMailIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    void shouldNotSendDuplicateEmailForSameEventId() throws Exception {
        String eventId = UUID.randomUUID().toString();

        String event = NotificationTestRequests.userNotificationEvent(eventId, "lera@example.com", "CREATED");

        kafkaTemplate.send(NotificationTestConstants.USER_NOTIFICATIONS_TOPIC, event).get();
        kafkaTemplate.send(NotificationTestConstants.USER_NOTIFICATIONS_TOPIC, event).get();

        MimeMessage[] receivedMessages = waitForEmails(1, 7000);
        assertThat(receivedMessages).hasSize(1);
    }
}
