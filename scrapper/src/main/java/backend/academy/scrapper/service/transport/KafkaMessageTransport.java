package backend.academy.scrapper.service.transport;

import backend.academy.common.model.LinkUpdate;
import backend.academy.scrapper.config.ScrapperConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnExpression(
    "'${app.message-transport}'.equals('KAFKA')"
        + " || '${app.message-transport}'.equals('HYBRID')"
)
public class KafkaMessageTransport implements MessageTransport {

    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;
    private final ScrapperConfig config;

    @Override
    public void sendLinkUpdate(LinkUpdate update) {
        String key = DigestUtils.md5DigestAsHex(update.url().getBytes()); // любой устойчивый ключ
        kafkaTemplate.send(config.kafka().topics().linkUpdates(), key, update);
    }
}
