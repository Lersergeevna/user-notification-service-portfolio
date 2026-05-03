# User Notification Service Homework

Учебный проект с несколькими этапами развития user-service и notification-service.

## Branches

- feature/dbspring-4 — часть 4: DbSpring user-service
- feature/notification-service-5 — часть 5: notification-service
- feature/notification-service-6 — часть 6: user-notification-service
- feature/cloud-service-7 — часть 7: Spring Cloud services

## Parallel run

Проекты настроены для одновременного запуска:

- DbSpring user-service: 8080
- Part 5 notification-service: 8081
- Part 6 notification-service: 8082
- Part 7 api-gateway: 8083
- Part 7 notification-service: 8084
- Eureka discovery-server: 8761
- Config server: 8888
- Kafka: 9092
- MailHog: 8025
