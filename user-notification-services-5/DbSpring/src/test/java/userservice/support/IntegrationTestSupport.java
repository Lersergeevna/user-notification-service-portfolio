package userservice.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import userservice.repository.UserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Общая настройка интеграционных тестов REST API.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class IntegrationTestSupport {
    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clearDatabase() {
        userRepository.deleteAll();
    }

    /**
     * Создаёт пользователя через публичный REST API
     * и возвращает id созданной записи.
     *
     * @param name имя пользователя
     * @param email e-mail пользователя
     * @param age возраст пользователя
     * @return id созданного пользователя
     * @throws Exception если запрос к MockMvc завершился ошибкой
     */
    protected long createUser(String name, String email, int age) throws Exception {
        String requestBody = userRequestBody(name, email, age);

        String response = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(response);
        return jsonNode.get("id").asLong();
    }

    /**
     * Формирует JSON тела запроса пользователя.
     *
     * @param name имя пользователя
     * @param email e-mail пользователя
     * @param age возраст пользователя
     * @return JSON тела запроса
     */
    protected String userRequestBody(String name, String email, int age) {
        return """
                {
                  "name": "%s",
                  "email": "%s",
                  "age": %d
                }
                """.formatted(name, email, age);
    }
}
