package notificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Тип операции пользователя, для которой нужно отправить уведомление.
 */
@Schema(description = "Тип операции пользователя")
public enum NotificationOperation {
    CREATED,
    DELETED
}
