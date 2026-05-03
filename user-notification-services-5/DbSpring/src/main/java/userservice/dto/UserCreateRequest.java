package userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO запроса на создание или обновление пользователя.
 *
 * @param name имя пользователя
 * @param email e-mail пользователя
 * @param age возраст пользователя
 */
@Schema(
        description = "Тело запроса для создания "
                + "или обновления пользователя"
)
public record UserCreateRequest(
        @Schema(
                description = "Имя пользователя",
                example = "Лера",
                minLength = 1,
                maxLength = 100,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Имя не должно быть пустым.")
        @Size(
                min = 1,
                max = 100,
                message = "Имя должно содержать от 1 до 100 символов."
        )
        String name,

        @Schema(
                description = "E-mail пользователя",
                example = "lera@example.com",
                minLength = 1,
                maxLength = 150,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "E-mail не должен быть пустым.")
        @Email(message = "E-mail имеет некорректный формат.")
        @Size(
                min = 1,
                max = 150,
                message = "E-mail должен содержать от 1 до 150 символов."
        )
        String email,

        @Schema(
                description = "Возраст пользователя",
                example = "28",
                minimum = "1",
                maximum = "130",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "Возраст пользователя обязателен.")
        @Min(value = 1, message = "Возраст должен быть от 1 до 130 лет.")
        @Max(value = 130, message = "Возраст должен быть от 1 до 130 лет.")
        Integer age
) {
}