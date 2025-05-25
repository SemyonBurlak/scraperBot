package backend.academy.scrapper.service.transport;

import backend.academy.common.model.LinkUpdate;
import backend.academy.scrapper.client.BotApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@ConditionalOnExpression(
    "'${app.message-transport}'.equals('HTTP')"
        + " || '${app.message-transport}'.equals('HYBRID')"
)
public class HttpMessageTransport implements MessageTransport {

    private final BotApiClient botApiClient;

    @Override
    public void sendLinkUpdate(LinkUpdate update) {
        botApiClient.sendUpdate(update);
    }
}
