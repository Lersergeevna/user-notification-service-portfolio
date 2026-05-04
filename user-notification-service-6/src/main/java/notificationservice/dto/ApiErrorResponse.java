package notificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO ответа с информацией об ошибке.
 *
 * @param timestamp время формирования ответа
 * @param status HTTP-статус ответа
 * @param error текстовое описание HTTP-статуса
 * @param message основное сообщение об ошибке
 * @param path путь запроса, на котором произошла ошибка
 * @param details дополнительные детали ошибки
 */
@Schema(description = "Ответ с информацией об ошибке")
public record ApiErrorResponse(
        @Schema(
                description = "Время возникновения ошибки",
                example = "2026-04-26T14:30:00"
        )
        LocalDateTime timestamp,

        @Schema(
                description = "Код HTTP-статуса",
                example = "400"
        )
        int status,

        @Schema(
                description = "Описание HTTP-статуса",
                example = "Некорректный запрос"
        )
        String error,

        @Schema(
                description = "Сообщение об ошибке",
                example = "Ошибка валидации входных данных."
        )
        String message,

        @Schema(
                description = "Путь запроса",
                example = "/api/notifications/email"
        )
        String path,

        @Schema(description = "Дополнительные детали ошибки")
        List<String> details
) {
}
