package backend.academy.bot.kafka;

import backend.academy.bot.service.UpdateDispatcher;
import backend.academy.common.model.LinkUpdate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@EnableKafka
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.message-transport", havingValue = "KAFKA")
@Slf4j
public class LinkUpdateKafkaListener {
    private final UpdateDispatcher updateDispatcher;

    @KafkaListener(topics = "${app.kafka.topics.link-updates}", groupId = "${spring.kafka.consumer.group-id}")
    public void onUpdate(ConsumerRecord<String, LinkUpdate> record) {
        LinkUpdate update = record.value();
        log.info("Kafka: key={} offset={} id={}", record.key(), record.offset(), update.id());

        updateDispatcher.dispatch(update);
    }

    @KafkaListener(topics = "${app.kafka.topics.dlq}", groupId = "bot-dlt")
    public void onDlq() {
        // обработка сообщения из dlq
    }
}
