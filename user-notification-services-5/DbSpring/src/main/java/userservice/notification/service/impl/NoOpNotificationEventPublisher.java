package userservice.notification.service.impl;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import userservice.notification.model.UserNotificationEvent;
import userservice.notification.service.NotificationEventPublisher;

@Service
@ConditionalOnProperty(
        prefix = "app.kafka.notifications",
        name = "enabled",
        havingValue = "false",
        matchIfMissing = true
)
public class NoOpNotificationEventPublisher implements NotificationEventPublisher {
    @Override
    public void publish(UserNotificationEvent event) {
        // Kafka-уведомления отключены для текущего профиля.
    }
}
