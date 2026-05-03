package userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import userservice.entity.UserEntity;

/**
 * Репозиторий для работы с пользователями в базе данных.
 */
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * Проверяет, занят ли e-mail другим пользователем.
     *
     * @param email проверяемый e-mail
     * @param id идентификатор пользователя,
     *           которого нужно исключить из проверки
     * @return true, если e-mail занят другим пользователем
     */
    boolean existsByEmailAndIdNot(String email, Long id);

    /**
     * Проверяет, существует ли пользователь с указанным e-mail.
     *
     * @param email проверяемый e-mail
     * @return true, если пользователь с таким e-mail существует
     */
    boolean existsByEmail(String email);
}
