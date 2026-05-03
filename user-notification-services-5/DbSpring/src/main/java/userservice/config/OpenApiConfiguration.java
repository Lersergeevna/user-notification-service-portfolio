package userservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Настраивает общие сведения об API, которые отображаются в Swagger UI.
 */
@Configuration
public class OpenApiConfiguration {
    private static final String API_TITLE = "API сервиса пользователей";
    private static final String API_VERSION = "1.0.0";
    private static final String API_DESCRIPTION = "REST API для управления пользователями "
            + "со Swagger и HATEOAS-ссылками.";
    private static final String LOCAL_SERVER_URL = "http://localhost:8080";
    private static final String LOCAL_SERVER_DESCRIPTION = "Локальный сервер разработки";

    @Bean
    public OpenAPI userServiceOpenApi() {
        Server localServer = new Server()
                .url(LOCAL_SERVER_URL)
                .description(LOCAL_SERVER_DESCRIPTION);

        return new OpenAPI()
                .info(new Info()
                        .title(API_TITLE)
                        .version(API_VERSION)
                        .description(API_DESCRIPTION))
                .servers(List.of(localServer));
    }
}