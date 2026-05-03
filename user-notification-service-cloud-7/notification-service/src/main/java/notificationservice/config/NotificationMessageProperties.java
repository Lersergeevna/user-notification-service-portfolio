package notificationservice.config;

import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import notificationservice.dto.NotificationOperation;

/**
 * Внешняя конфигурация шаблонов email-уведомлений.
 *
 * @param templates шаблоны сообщений по типу операции пользователя
 */
@ConfigurationProperties(prefix = "app.notifications.messages")
public record NotificationMessageProperties(
        Map<NotificationOperation, Template> templates
) {

    /**
     * Шаблон email-сообщения.
     *
     * @param subject тема письма
     * @param body текст письма
     */
    public record Template(
            String subject,
            String body
    ) {
    }
}
