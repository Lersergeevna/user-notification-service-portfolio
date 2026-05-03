package notificationservice.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import notificationservice.exception.NotificationDeliveryException;

/**
 * Координирует отправку уведомлений независимо от источника события.
 */
@Service
public class NotificationDispatchService {
    private static final Logger log = LoggerFactory.getLogger(NotificationDispatchService.class);

    private final List<NotificationSender> notificationSenders;

    public NotificationDispatchService(List<NotificationSender> notificationSenders) {
        Assert.notEmpty(notificationSenders, "Должен быть настроен хотя бы один канал отправки уведомлений.");
        this.notificationSenders = List.copyOf(notificationSenders);
    }

    /**
     * Отправляет уведомление по нормализованной команде.
     *
     * @param command команда отправки уведомления
     */
    public void dispatch(NotificationCommand command) {
        boolean attempted = false;
        boolean delivered = false;
        NotificationDeliveryException lastDeliveryException = null;

        for (NotificationSender notificationSender : notificationSenders) {
            if (!notificationSender.supports(command)) {
                continue;
            }

            attempted = true;
            try {
                notificationSender.send(command);
                delivered = true;
            } catch (NotificationDeliveryException ex) {
                lastDeliveryException = ex;
                log.error(
                        "Канал {} не смог доставить уведомление для операции {}.",
                        notificationSender.getClass().getSimpleName(),
                        command.operation(),
                        ex
                );
            }
        }

        if (!attempted) {
            log.warn("Не найден подходящий канал отправки для операции {}.", command.operation());
            return;
        }

        if (!delivered && lastDeliveryException != null) {
            throw lastDeliveryException;
        }
    }
}
