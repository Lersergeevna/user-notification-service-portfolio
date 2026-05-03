# user-notification-service-cloud

Проект переведён в multi-module Maven и дополнен Spring Cloud паттернами.

| Паттерн | Модуль | Реализация |
|---|---|---|
| API Gateway | `api-gateway` | Spring Cloud Gateway Server Web MVC |
| External Configuration | `config-server` | Spring Cloud Config Server с native config-repo |
| Service Discovery | `discovery-server` | Netflix Eureka Server / Eureka Client |
| Circuit Breaker | `notification-service` | Spring Cloud CircuitBreaker + Resilience4j вокруг отправки email |

## Модули

```text
user-notification-service-cloud
├── api-gateway
├── config-server
├── discovery-server
└── notification-service
```

## Как запускать локально

Технически запускать удобнее в таком порядке. Это не порядок паттернов, а порядок локального старта зависимых сервисов:

1. `discovery-server` — порт `8761`.
2. `config-server` — порт `8888`.
3. `notification-service` — порт `8081`.
4. `api-gateway` — порт `8080`.

Из корня проекта:

```bash
mvn clean package

mvn -pl discovery-server spring-boot:run
mvn -pl config-server spring-boot:run
mvn -pl notification-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

REST-запросы теперь можно отправлять через gateway:

```text
POST http://localhost:8080/api/notifications/email
```

Сам `notification-service` всё ещё доступен напрямую:

```text
POST http://localhost:8081/api/notifications/email
```

## Проверка Eureka

Открыть:

```text
http://localhost:8761
```

После запуска клиентов там должны появиться:

- `API-GATEWAY`
- `NOTIFICATION-SERVICE`

## Проверка Config Server

Открыть:

```text
http://localhost:8888/notification-service/default
http://localhost:8888/api-gateway/default
```

Config Server отдаёт общие настройки из:

```text
config-server/src/main/resources/config-repo
```

Локальные значения в `notification-service/src/main/resources/application.properties` оставлены как fallback, чтобы сервис мог стартовать локально даже при недоступном Config Server.

## Проверка API Gateway

Маршрут настроен так, чтобы запросы:

```text
/api/notifications/**
```

уходили в сервис:

```text
lb://notification-service
```

То есть gateway использует service discovery, а не жёсткий адрес `localhost:8081`.

## Что делает Circuit Breaker

В `EmailNotificationService` отправка письма обёрнута в circuit breaker `mailSender`.
Если SMTP начинает падать, circuit breaker временно прекращает попытки отправки, чтобы сервис не тратил ресурсы на заведомо неуспешные вызовы.

Настройки лежат в:

```text
notification-service/src/main/resources/application.properties
```

```properties
resilience4j.circuitbreaker.instances.mailSender.failure-rate-threshold=50
resilience4j.circuitbreaker.instances.mailSender.minimum-number-of-calls=5
resilience4j.circuitbreaker.instances.mailSender.sliding-window-size=10
resilience4j.circuitbreaker.instances.mailSender.wait-duration-in-open-state=30s
```

## Структура тестов

Тесты не свалены в один общий класс, а разделены по проверяемой логике:

```text
apigateway.ApiGatewayApplicationTest
configserver.ConfigServerApplicationTest
discoveryserver.DiscoveryServerApplicationTest
notificationservice.api.NotificationEmailApiSuccessIntegrationTest
notificationservice.api.NotificationEmailApiFailureIntegrationTest
notificationservice.api.NotificationEmailApiValidationIntegrationTest
notificationservice.kafka.KafkaNotificationDeliveryIntegrationTest
notificationservice.kafka.KafkaNotificationIdempotencyIntegrationTest
notificationservice.health.NotificationServiceHealthIntegrationTest
notificationservice.service.EmailNotificationCircuitBreakerTest
```

Общие тестовые JSON-заготовки вынесены в `NotificationTestRequests`, а общие константы — в `NotificationTestConstants`.
