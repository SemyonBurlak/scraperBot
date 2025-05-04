package backend.academy.scrapper;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.common.model.LinkUpdate;
import backend.academy.scrapper.config.ScrapperConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = { "link‑updates", "link‑updates‑dlt" })
class ScrapperModuleKafkaIntegrationTest {

    @Autowired EmbeddedKafkaBroker broker;
    @Autowired KafkaTemplate<String, String> template;
    @Autowired ObjectMapper om;
    @Autowired ScrapperConfig config;
    @Autowired MessageListenerContainer listenerContainer;

    @BeforeAll static void setupContainer() { /* nothing */ }

    @AfterAll static void tearDown() { /* nothing */ }

    @DynamicPropertySource
    static void kafkaProps(DynamicPropertyRegistry r) {
        r.add("spring.kafka.bootstrap‑servers", () -> broker.getBrokersAsString());
    }

    @Test
    void validMessageIsConsumed() {
        LinkUpdate upd = new LinkUpdate(1L, "http://url", "desc", new long[]{ 10L });
        template.send(config.kafka().topics().linkUpdates(), "key", om.writeValueAsString(upd));
        Awaitility.await().untilAsserted(() -> {
            // ваш бин‑листенер внутри scrapper должен отправить HTTP в bot,
            // или же проверить side‑effect в БД, в DAO и т.п.
            assertThat(/* проверка side‑effect */).isTrue();
        });
    }

    @Test
    void invalidJsonGoesToDlt() {
        // сломанный JSON
        template.send(new ProducerRecord<>(config.kafka().topics().linkUpdates(), "bad", "{not: json"));
        Awaitility.await().untilAsserted(() -> {
            ConsumerRecord<String, String> rec = broker.consumeFromAnEmbeddedTopic("link‑updates‑dlt").iterator().next();
            assertThat(rec.value()).contains("not: json");
        });
    }

    @Test
    void invalidFieldsGoesToDlt() {
        // JSON, не соответствующий валидации (e.g. missing id)
        template.send(config.kafka().topics().linkUpdates(), "k", "{\"url\":\"u\",\"tgChatIds\":[]}");
        Awaitility.await().untilAsserted(() -> {
            ConsumerRecord<String, String> rec = broker.consumeFromAnEmbeddedTopic("link‑updates‑dlt").iterator().next();
            assertThat(rec.value()).contains("ID and URL are mandatory");
        });
    }
}
