package userservice.mapper;

import userservice.dto.UserCreateRequest;
import userservice.dto.UserResponse;
import userservice.entity.UserEntity;

/**
 * Преобразует объекты пользователя между DTO и JPA-сущностью.
 */
public final class UserMapper {
    private UserMapper() {
    }

    /**
     * Создаёт JPA-сущность пользователя из DTO запроса.
     *
     * @param request исходные данные пользователя
     * @param normalizedEmail e-mail, приведённый к единому формату
     * @return новая сущность пользователя
     */
    public static UserEntity toEntity(UserCreateRequest request, String normalizedEmail) {
        return new UserEntity(request.name().trim(), normalizedEmail, request.age());
    }

    /**
     * Обновляет поля существующей сущности пользователя.
     *
     * @param userEntity сущность, которую нужно обновить
     * @param request новые данные пользователя
     * @param normalizedEmail e-mail, приведённый к единому формату
     */
    public static void applyUpdate(UserEntity userEntity,
                                   UserCreateRequest request,
                                   String normalizedEmail) {
        userEntity.setName(request.name().trim());
        userEntity.setEmail(normalizedEmail);
        userEntity.setAge(request.age());
    }

    /**
     * Создаёт DTO ответа из JPA-сущности пользователя.
     *
     * @param userEntity сущность пользователя
     * @return DTO ответа с данными пользователя
     */
    public static UserResponse toResponse(UserEntity userEntity) {
        return new UserResponse(
                userEntity.getId(),
                userEntity.getName(),
                userEntity.getEmail(),
                userEntity.getAge(),
                userEntity.getCreatedAt()
        );
    }
}
