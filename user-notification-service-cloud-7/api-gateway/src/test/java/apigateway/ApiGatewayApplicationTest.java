package apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Проверяет, что API Gateway поднимает Spring context с маршрутом до notification-service.
 */
@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.cloud.gateway.server.webmvc.routes[0].id=notification-service-test-route",
        "spring.cloud.gateway.server.webmvc.routes[0].uri=http://localhost:8081",
        "spring.cloud.gateway.server.webmvc.routes[0].predicates[0]=Path=/api/notifications/**"
})
class ApiGatewayApplicationTest {

    @Test
    void contextLoads() {
    }
}
