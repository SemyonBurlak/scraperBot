package backend.academy.scrapper.config;

import backend.academy.common.model.LinkUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.ProducerListener;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class KafkaDlqConfig {

    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;
    private final ScrapperConfig config;

    @Bean
    public ProducerListener<String, LinkUpdate> producerDlqListener() {

        return new ProducerListener<>() {

            @Override
            public void onError(
                    ProducerRecord<String, LinkUpdate> record, RecordMetadata metadata, Exception exception) {

                log.error(
                        "Ошибка отправки в updates-topic. topic={}, key={}, reason={}",
                        record.topic(),
                        record.key(),
                        exception.getMessage());

                kafkaTemplate
                        .send(config.kafka().topics().dlq(), record.key(), record.value())
                        .whenComplete((res, ex) -> {
                            if (ex == null) {
                                log.warn(
                                        "Cообщение в dlq, partition={}, offset={}",
                                        res.getRecordMetadata().partition(),
                                        res.getRecordMetadata().offset());
                            } else {
                                log.error("Ошибка отправки в dlq", ex);
                            }
                        });
            }
        };
    }
}
