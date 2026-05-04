package notificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO запроса на отправку email-уведомления.
 *
 * @param email адрес электронной почты получателя
 * @param operation тип операции пользователя
 */
@Schema(description = "Тело запроса для отправки email-уведомления")
public record SendNotificationRequest(
        @NotBlank(message = "Электронная почта не должна быть пустой.")
        @Email(message = "Некорректный формат электронной почты.")
        @Schema(
                description = "E-mail получателя уведомления",
                example = "lera@example.com",
                minLength = 1,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String email,

        @NotNull(message = "Операция не должна быть пустой.")
        @Schema(
                description = "Тип операции пользователя",
                example = "CREATED",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        NotificationOperation operation
) {
}
