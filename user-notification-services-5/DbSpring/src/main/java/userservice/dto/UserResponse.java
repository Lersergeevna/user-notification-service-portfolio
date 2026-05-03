package userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

/**
 * DTO ответа с данными пользователя.
 *
 * @param id идентификатор пользователя
 * @param name имя пользователя
 * @param email e-mail пользователя
 * @param age возраст пользователя
 * @param createdAt дата и время создания пользователя
 */
@Schema(description = "Данные пользователя в ответе")
@Relation(collectionRelation = "users")
public record UserResponse(
        @Schema(description = "Id пользователя", example = "1")
        Long id,

        @Schema(description = "Имя пользователя", example = "Лера")
        String name,

        @Schema(description = "E-mail пользователя", example = "lera@example.com")
        String email,

        @Schema(description = "Возраст пользователя", example = "25")
        Integer age,

        @Schema(
                description = "Дата и время создания пользователя",
                example = "2026-04-25T14:30:00"
        )
        LocalDateTime createdAt
) {
}
