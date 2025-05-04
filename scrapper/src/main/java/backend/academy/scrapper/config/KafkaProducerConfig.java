package backend.academy.scrapper.config;

import backend.academy.common.model.LinkUpdate;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
@RequiredArgsConstructor
public class KafkaProducerConfig {
    private final ScrapperConfig config;

    @Bean
    public NewTopic topic() {
        return TopicBuilder.name(config.kafka().topics().linkUpdates())
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic dltTopic() {
        return TopicBuilder.name(config.kafka().topics().dlq())
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    KafkaTemplate<String, LinkUpdate> kafkaTemplate(ProducerFactory<String, LinkUpdate> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
