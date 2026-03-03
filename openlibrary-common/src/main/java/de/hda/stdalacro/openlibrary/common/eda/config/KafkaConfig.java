package de.hda.stdalacro.openlibrary.common.eda.config;

import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaTopics;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
@Configuration
@EnableKafka
@Getter
@Slf4j
public class KafkaConfig {

    @Value("${APP_KAFKA_URL:localhost:9092}")
    private String bootstrapServer;

    @PostConstruct
    public void logging() {
        log.info("Kafka is enabled. Bootstrap server: {}", bootstrapServer);
    }

    @Bean
    public KafkaAdmin.NewTopics topics() {
        return new KafkaAdmin.NewTopics(

                // User
                TopicBuilder.name(OpenLibKafkaTopics.USER_COMMANDS)
                        .partitions(1)
                        .replicas(1)
                        .build(),
                TopicBuilder.name(OpenLibKafkaTopics.USER_EVENTS)
                        .partitions(1)
                        .replicas(1)
                        .build(),

                // Book
                TopicBuilder.name(OpenLibKafkaTopics.BOOK_EVENTS)
                        .partitions(1)
                        .replicas(1)
                        .compact()
                        .build(),

                // Loan
                TopicBuilder.name(OpenLibKafkaTopics.LOAN_COMMANDS)
                        .partitions(1)
                        .replicas(1)
                        .build(),
                TopicBuilder.name(OpenLibKafkaTopics.LOAN_EVENTS)
                        .partitions(1)
                        .replicas(1)
                        .build()
        );
    }
}
