package notificationservice.support;

/**
 * Фабрика JSON-запросов и событий для интеграционных тестов notification-service.
 */
public final class NotificationTestRequests {

    private NotificationTestRequests() {
    }

    /**
     * Формирует JSON-запрос на отправку email-уведомления.
     *
     * @param email адрес электронной почты получателя
     * @param operation операция пользователя
     * @return JSON запроса
     */
    public static String emailRequest(String email, String operation) {
        return """
                {
                  "email": "%s",
                  "operation": "%s"
                }
                """.formatted(email, operation);
    }

    /**
     * Формирует JSON Kafka-события о пользователе.
     *
     * @param eventId идентификатор события
     * @param email адрес электронной почты получателя
     * @param operation операция пользователя
     * @return JSON Kafka-события
     */
    public static String userNotificationEvent(String eventId, String email, String operation) {
        return """
                {
                  "eventId": "%s",
                  "email": "%s",
                  "operation": "%s"
                }
                """.formatted(eventId, email, operation);
    }
}
