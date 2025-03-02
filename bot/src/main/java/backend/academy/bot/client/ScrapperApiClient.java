package backend.academy.bot.client;


import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import backend.academy.common.model.RemoveLinkRequest;
import backend.academy.common.model.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface ScrapperApiClient {

    @PostExchange(url = "/tg-chat/{id}")
    ResponseEntity<Void> registerChat(@PathVariable("id") Long id);

    @DeleteExchange(url = "/tg-chat/{id}")
    ResponseEntity<Void> deleteChat(@PathVariable("id") Long id);

    @GetExchange(url = "/links")
    ResponseEntity<ListLinksResponse> getLinks(@RequestHeader("Tg-Chat-Id") Long tgChatId);

    @PostExchange(url = "/links")
    ResponseEntity<LinkResponse> addLink(@RequestHeader("Tg-Chat-Id") Long tgChatId,
                                         @RequestBody AddLinkRequest request);

    @DeleteExchange(url = "/links")
    ResponseEntity<LinkResponse> removeLink(@RequestHeader("Tg-Chat-Id") Long tgChatId,
                                                  @RequestBody RemoveLinkRequest request);
}
