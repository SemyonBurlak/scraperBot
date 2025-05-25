package backend.academy.scrapper;

import static org.mockito.Mockito.*;

import backend.academy.common.model.LinkUpdate;
import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.service.transport.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class HybridMessageTransportTest {

    private final ScrapperConfig cfg = new ScrapperConfig(
        "ORM", "KAFKA",
        null, null, null, null, null);

    private final HttpMessageTransport   http   = mock(HttpMessageTransport.class);
    private final KafkaMessageTransport  kafka  = mock(KafkaMessageTransport.class);

    private final MessageTransport hybrid = new HybridMessageTransport(http, kafka, cfg);

    private final LinkUpdate upd = new LinkUpdate(
        1L, "http://test", "upd", List.of(1L));

    @Test
    void fallbackToHttp_whenKafkaFails() {
        doThrow(new RuntimeException("kafka down"))
            .when(kafka).sendLinkUpdate(upd);

        hybrid.sendLinkUpdate(upd);

        verify(kafka).sendLinkUpdate(upd);
        verify(http).sendLinkUpdate(upd);
    }

    @Test
    void fallbackToKafka_whenHttpPrimary() {
        ScrapperConfig cfgHttp = Mockito.spy(cfg);
        when(cfgHttp.messageTransport()).thenReturn("HTTP");

        MessageTransport h = new HybridMessageTransport(http, kafka, cfgHttp);

        doThrow(new RuntimeException("http down"))
            .when(http).sendLinkUpdate(upd);

        h.sendLinkUpdate(upd);

        verify(http).sendLinkUpdate(upd);
        verify(kafka).sendLinkUpdate(upd);
    }
}
