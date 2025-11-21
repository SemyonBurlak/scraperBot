package backend.academy.scrapper;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.common.model.LinkUpdate;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
class KafkaProducerTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka"));

    @Autowired
    private KafkaTemplate<String, LinkUpdate> kafkaTemplate;

    private static KafkaConsumer<String, LinkUpdate> consumer;

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @BeforeAll
    static void setUpConsumer() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-consumer-group");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                org.springframework.kafka.support.serializer.JsonDeserializer.class);
        props.put("spring.json.value.default.type", LinkUpdate.class);
        props.put("spring.json.trusted.packages", "*");
        props.put("lombok.accessors.fluent", "true");

        consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList("link-updates"));
    }

    @AfterAll
    static void tearDown() {
        consumer.close();
    }

    @Test
    void whenSendLinkUpdate_thenMessageReceived() {
        LinkUpdate update = new LinkUpdate()
                .id(42L)
                .url("https://example.com/page")
                .description("Test description")
                .tgChatIds(List.of(1001L, 1002L));

        kafkaTemplate.send("link-updates", update.id().toString(), update);
        kafkaTemplate.flush();

        ConsumerRecord<String, LinkUpdate> record =
                consumer.poll(Duration.ofSeconds(10)).iterator().next();

        assertThat(record).isNotNull();
        assertThat(record.key()).isEqualTo("42");
        LinkUpdate received = record.value();
        assertThat(received.id()).isEqualTo(42L);
        assertThat(received.url()).isEqualTo("https://example.com/page");
        assertThat(received.description()).isEqualTo("Test description");
        assertThat(received.tgChatIds()).containsExactly(1001L, 1002L);
    }
}
