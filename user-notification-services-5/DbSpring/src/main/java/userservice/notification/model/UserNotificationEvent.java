package userservice.notification.model;

/**
 * Событие с данными, необходимыми
 * для отправки уведомления о пользователе.
 *
 * @param email e-mail получателя
 * @param operation операция, после которой создано уведомление
 */
public record UserNotificationEvent(
        String email,
        NotificationOperation operation
) {
}
