package userservice.notification.service;

import userservice.notification.model.UserNotificationEvent;

/**
 * Публикует события уведомлений о пользователях
 * в настроенный канал уведомлений.
 */
public interface NotificationEventPublisher {

    /**
     * Публикует событие уведомления.
     *
     * @param event событие уведомления
     */
    void publish(UserNotificationEvent event);
}
