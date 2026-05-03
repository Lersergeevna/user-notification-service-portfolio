package userservice.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import userservice.support.IntegrationTestSupport;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Проверяет успешные сценарии пользовательского REST API.
 */
class UserControllerSuccessTest extends IntegrationTestSupport {

    @Test
    @DisplayName("POST /api/users создаёт пользователя")
    void createUser_shouldReturnCreatedUserDto() throws Exception {
        String requestBody = userRequestBody("Лера", "Lera@Example.com", 25);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Лера"))
                .andExpect(jsonPath("$.email").value("lera@example.com"))
                .andExpect(jsonPath("$.age").value(25))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("GET /api/users/{id} возвращает существующего пользователя")
    void getUserById_shouldReturnUser() throws Exception {
        long userId = createUser("Мила", "mila@example.com", 30);

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("Мила"))
                .andExpect(jsonPath("$.email").value("mila@example.com"))
                .andExpect(jsonPath("$.age").value(30));
    }

    @Test
    @DisplayName("GET /api/users возвращает список пользователей")
    void getAllUsers_shouldReturnUsersList() throws Exception {
        createUser("Анна", "anna@example.com", 21);
        createUser("Катя", "kate@example.com", 22);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.users.length()").value(2));
    }

    @Test
    @DisplayName("PUT /api/users/{id} обновляет пользователя")
    void updateUser_shouldReturnUpdatedUser() throws Exception {
        long userId = createUser("Старое имя", "old@example.com", 20);
        String requestBody = userRequestBody("Новое имя", "NEW@example.com", 35);

        mockMvc.perform(put("/api/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("Новое имя"))
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.age").value(35));
    }

    @Test
    @DisplayName("DELETE /api/users/{id} удаляет пользователя")
    void deleteUser_shouldReturnNoContent() throws Exception {
        long userId = createUser("Удалить", "delete@example.com", 28);

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isNotFound());
    }
}
