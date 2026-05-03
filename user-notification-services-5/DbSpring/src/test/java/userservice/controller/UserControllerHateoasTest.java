package userservice.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import userservice.support.IntegrationTestSupport;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Проверяет HATEOAS-ссылки в ответах пользовательского REST API.
 */
class UserControllerHateoasTest extends IntegrationTestSupport {

    @Test
    @DisplayName(
            "POST /api/users возвращает HATEOAS-ссылки "
                    + "созданного пользователя"
    )
    void createUser_shouldReturnHateoasLinks() throws Exception {
        String requestBody = userRequestBody("Лера", "lera@example.com", 25);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.users.href").exists());
    }

    @Test
    @DisplayName("GET /api/users/{id} возвращает HATEOAS-ссылки пользователя")
    void getUserById_shouldReturnHateoasLinks() throws Exception {
        long userId = createUser("Мила", "mila@example.com", 30);

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.users.href").exists());
    }

    @Test
    @DisplayName("GET /api/users возвращает HATEOAS-ссылки каждого пользователя")
    void getAllUsers_shouldReturnHateoasLinksForEveryUser() throws Exception {
        createUser("Анна", "anna@example.com", 21);
        createUser("Катя", "kate@example.com", 22);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.users[0]._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.users[0]._links.users.href").exists())
                .andExpect(jsonPath("$._embedded.users[1]._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.users[1]._links.users.href").exists());
    }

    @Test
    @DisplayName(
            "PUT /api/users/{id} возвращает HATEOAS-ссылки "
                    + "обновлённого пользователя"
    )
    void updateUser_shouldReturnHateoasLinks() throws Exception {
        long userId = createUser("Старое имя", "old@example.com", 20);
        String requestBody = userRequestBody("Новое имя", "new@example.com", 35);

        mockMvc.perform(put("/api/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.users.href").exists());
    }
}
