package userservice.documentation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import userservice.support.IntegrationTestSupport;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Проверяет доступность и базовое содержание OpenAPI-документации.
 */
class OpenApiDocumentationTest extends IntegrationTestSupport {

    @Test
    @DisplayName("GET /v3/api-docs возвращает OpenAPI-документацию")
    void openApiDocs_shouldBeAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API сервиса пользователей"))
                .andExpect(jsonPath("$.paths['/api/users']").exists())
                .andExpect(jsonPath("$.paths['/api/users/{id}']").exists());
    }
}
