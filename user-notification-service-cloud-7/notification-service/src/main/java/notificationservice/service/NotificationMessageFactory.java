package notificationservice.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import notificationservice.config.NotificationMessageProperties.Template;
import notificationservice.config.NotificationMessageProperties;
import notificationservice.dto.NotificationOperation;

/**
 * Фабрика готовых email-сообщений по типу операции пользователя.
 */
@Component
public class NotificationMessageFactory {
    private static final String SITE_NAME_PLACEHOLDER = "{siteName}";

    private final Map<NotificationOperation, Template> templates;
    private final String siteName;

    public NotificationMessageFactory(NotificationMessageProperties properties,
                                      @Value("${app.site.name}") String siteName) {
        Assert.notEmpty(properties.templates(), "Должен быть настроен хотя бы один шаблон уведомления.");
        this.templates = Map.copyOf(properties.templates());
        this.siteName = siteName;
    }

    /**
     * Возвращает тему и текст письма для указанной операции.
     *
     * @param operation тип операции пользователя
     * @return готовое сообщение для отправки
     */
    public NotificationMessage build(NotificationOperation operation) {
        Template template = templates.get(operation);
        if (template == null) {
            throw new IllegalArgumentException("Для операции %s не найден шаблон уведомления.".formatted(operation));
        }
        return new NotificationMessage(template.subject(), buildBody(template.body()));
    }

    private String buildBody(String bodyTemplate) {
        return bodyTemplate.replace(SITE_NAME_PLACEHOLDER, siteName);
    }
}
