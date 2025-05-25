package backend.academy.scrapper.service.transport;

import backend.academy.common.model.LinkUpdate;
import backend.academy.scrapper.config.ScrapperConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Primary
@Service
@RequiredArgsConstructor
@Slf4j
public class HybridMessageTransport implements MessageTransport {

    private final HttpMessageTransport   http;
    private final KafkaMessageTransport  kafka;
    private final ScrapperConfig         cfg;

    @Override
    public void sendLinkUpdate(LinkUpdate upd) {
        if ("KAFKA".equals(cfg.messageTransport()))
            tryKafkaThenHttp(upd);
        else
            tryHttpThenKafka(upd);
    }

    private void tryKafkaThenHttp(LinkUpdate u) {
        try {
            kafka.sendLinkUpdate(u);
        } catch (Exception ex) {
            log.warn("Kafka failed, fallback to HTTP", ex);
            http.sendLinkUpdate(u);
        }
    }

    private void tryHttpThenKafka(LinkUpdate u) {
        try {
            http.sendLinkUpdate(u);
        } catch (Exception ex) {
            log.warn("HTTP failed, fallback to Kafka", ex);
            kafka.sendLinkUpdate(u);
        }
    }
}
