package backend.academy.scrapper.client;

import backend.academy.common.model.LinkUpdate;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface BotApiClient {
    @PostExchange("/update")
    void sendUpdate(@RequestBody LinkUpdate update);
}
