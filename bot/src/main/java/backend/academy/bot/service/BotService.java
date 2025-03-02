package backend.academy.bot.service;

import backend.academy.bot.client.ScrapperApiClient;
import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.ApiErrorResponse;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import backend.academy.common.model.RemoveLinkRequest;
import backend.academy.common.model.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;


@Service
@Slf4j
@RequiredArgsConstructor
public class BotService {
    private final ScrapperApiClient scrapperApiClient;

    public void registerChat(Long chatId) {
        ResponseEntity<Void> response = scrapperApiClient.registerChat(chatId);
        if (response.getStatusCode().is2xxSuccessful()) {
            log.info("Chat (id: {}) successfully registered", chatId);
        } else {
            String errorMessage = String.format(
                "Error registering chat (id " + chatId + "). HTTP status: " + response.getStatusCode()
            );

            log.error(errorMessage);
            throw new RuntimeException(errorMessage);
        }
    }

    public boolean isChatRegistered(long chatId) {
        ResponseEntity<Void> response = scrapperApiClient.registerChat(chatId);
        return response.getStatusCode().value() != HttpStatus.NOT_FOUND.value();
    }

    public ListLinksResponse getLinks(long chatId) {
        ResponseEntity<ListLinksResponse> response = scrapperApiClient.getLinks(chatId);
        if (response.getStatusCode().is2xxSuccessful() && response.hasBody()) {
            return response.getBody();
        } else {
            String errorMessage =
                "Error getting links (chat id:  " + chatId + "). HTTP status: " + response.getStatusCode();
            log.error(errorMessage);
            throw new RuntimeException(errorMessage);
        }
    }


    public ResponseEntity<LinkResponse> addLink(long chatId, AddLinkRequest linkRequest) throws HttpClientErrorException {
        log.info("Добавление ссылки {} для чата {}", chatId, linkRequest.toString());
        return scrapperApiClient.addLink(chatId, linkRequest);
    }

    public ResponseEntity<LinkResponse> removeLink(long chatId, RemoveLinkRequest request) throws HttpClientErrorException {
        log.info("Удаление ссылки {} для чата {}", request.link(), chatId);
        return scrapperApiClient.removeLink(chatId, request);
    }
}
