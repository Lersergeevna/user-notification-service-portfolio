package userservice.notification.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import userservice.notification.model.UserNotificationEvent;
import userservice.notification.service.NotificationEventPublisher;

/**
 * Публикует события уведомлений о пользователях в Kafka.
 */
@Service
@ConditionalOnProperty(
        prefix = "app.kafka.notifications",
        name = "enabled",
        havingValue = "true"
)
public class KafkaNotificationEventPublisher implements NotificationEventPublisher {
    private final KafkaTemplate<String, UserNotificationEvent> kafkaTemplate;
    private final String topic;

    public KafkaNotificationEventPublisher(KafkaTemplate<String, UserNotificationEvent> kafkaTemplate,
                                           @Value("${app.kafka.notifications.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publish(UserNotificationEvent event) {
        kafkaTemplate.send(topic, event.email(), event);
    }
}
