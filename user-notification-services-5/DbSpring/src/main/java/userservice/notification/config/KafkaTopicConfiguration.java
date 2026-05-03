package userservice.notification.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Создаёт Kafka-топик для уведомлений о пользователях.
 */
@Configuration
@ConditionalOnProperty(
        prefix = "app.kafka.notifications",
        name = "enabled",
        havingValue = "true"
)
public class KafkaTopicConfiguration {

    @Bean
    public NewTopic userNotificationsTopic(@Value("${app.kafka.notifications.topic}") String topic,
                                           @Value("${app.kafka.notifications.partitions:1}") int partitions,
                                           @Value("${app.kafka.notifications.replicas:1}") short replicas) {
        return TopicBuilder.name(topic)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }
}
