package notificationservice.service;

import java.util.Locale;

import notificationservice.dto.NotificationOperation;

/**
 * Команда на отправку уведомления, независимая от источника запроса.
 *
 * @param email адрес электронной почты получателя
 * @param operation тип операции пользователя
 */
public record NotificationCommand(
        String email,
        NotificationOperation operation
) {

    /**
     * Нормализует email при создании команды, чтобы все каналы получали единые данные.
     */
    public NotificationCommand {
        email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
