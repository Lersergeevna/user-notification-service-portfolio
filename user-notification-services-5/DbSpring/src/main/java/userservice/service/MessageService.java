package userservice.service;

/**
 * Предоставляет сообщения приложения по коду сообщения.
 */
public interface MessageService {

    /**
     * Возвращает сообщение по коду и подставляет в него аргументы.
     *
     * @param code код сообщения из набора сообщений приложения
     * @param args необязательные аргументы
     *             для форматирования сообщения
     * @return найденное сообщение
     */
    String getMessage(String code, Object... args);
}
