package userservice.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import userservice.support.IntegrationTestSupport;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Проверяет ошибки, валидацию и единый формат ошибочных ответов.
 */
class UserControllerErrorTest extends IntegrationTestSupport {

    @Test
    @DisplayName(
            "GET /api/users/{id} возвращает 404 "
                    + "для отсутствующего пользователя"
    )
    void getUserById_shouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Не найдено"))
                .andExpect(jsonPath("$.message").value("Пользователь с id=9999 не найден."));
    }

    @Test
    @DisplayName("GET /api/users/{id} возвращает 400 для неположительного id")
    void getUserById_shouldReturnBadRequestForInvalidId() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Некорректный запрос"))
                .andExpect(jsonPath("$.message")
                        .value("Некорректный id: 0. "
                                + "ID должен быть положительным числом."));
    }

    @Test
    @DisplayName("POST /api/users возвращает 400 при дублирующемся e-mail")
    void createUser_shouldFailOnDuplicateEmail() throws Exception {
        createUser("Первый", "duplicate@example.com", 22);
        String requestBody = userRequestBody("Второй", "duplicate@example.com", 23);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Некорректный запрос"))
                .andExpect(jsonPath("$.message")
                        .value("Пользователь с таким e-mail уже существует."));
    }

    @Test
    @DisplayName("PUT /api/users/{id} возвращает 400 при дублирующемся e-mail")
    void updateUser_shouldFailOnDuplicateEmail() throws Exception {
        createUser("Первый", "first@example.com", 20);
        long secondUserId = createUser("Второй", "second@example.com", 21);
        String requestBody = userRequestBody("Второй обновлённый", "first@example.com", 22);

        mockMvc.perform(put("/api/users/{id}", secondUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Некорректный запрос"))
                .andExpect(jsonPath("$.message")
                        .value("Пользователь с таким e-mail уже существует."));
    }

    @Test
    @DisplayName("POST /api/users возвращает 400 для невалидного тела запроса")
    void createUser_shouldFailOnInvalidBody() throws Exception {
        String requestBody = """
                {
                  "name": "",
                  "email": "wrong-email",
                  "age": 200
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Некорректный запрос"))
                .andExpect(jsonPath("$.message").value("Ошибка валидации входных данных."))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details", hasItem("Имя не должно быть пустым.")))
                .andExpect(jsonPath("$.details", hasItem("E-mail имеет некорректный формат.")))
                .andExpect(jsonPath("$.details",
                        hasItem("Возраст должен быть от 1 до 130 лет.")));
    }
}
