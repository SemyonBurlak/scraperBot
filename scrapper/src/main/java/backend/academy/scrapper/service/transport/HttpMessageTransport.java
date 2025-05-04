package backend.academy.scrapper.service.transport;

import backend.academy.common.model.LinkUpdate;
import backend.academy.scrapper.client.BotApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@ConditionalOnProperty(name = "app.message-transport", havingValue = "HTTP")
public class HttpMessageTransport implements MessageTransport {

    private final BotApiClient botApiClient;

    @Override
    public void sendLinkUpdate(LinkUpdate update) {
        botApiClient.sendUpdate(update);
    }
}
