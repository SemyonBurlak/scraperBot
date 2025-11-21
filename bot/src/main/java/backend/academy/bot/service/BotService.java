package backend.academy.bot.service;

import backend.academy.bot.client.ScrapperApiClient;
import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import backend.academy.common.model.RemoveLinkRequest;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

@Service
@Slf4j
@RequiredArgsConstructor
@SuppressFBWarnings(value = "CRLF_INJECTION_LOGS", justification = "id is a Long and cannot contain CRLF characters")
public class BotService {
    private final ScrapperApiClient scrapperApiClient;

    public void registerChat(Long chatId) {
        ResponseEntity<Void> response = scrapperApiClient.registerChat(chatId);
        if (response.getStatusCode().is2xxSuccessful()) {
            log.info("Чат с id: {} успешно зарестрирован", chatId);
        } else {
            log.error("Ошибка регистриции чата (id {}). HTTP status: {}", chatId, response.getStatusCode());
            throw new RuntimeException(
                    "Ошибка регистриции чата (id " + chatId + "). HTTP status: " + response.getStatusCode());
        }
    }

    public boolean isChatRegistered(long chatId) {
        ResponseEntity<Void> response = scrapperApiClient.registerChat(chatId);
        return response.getStatusCode().value() != HttpStatus.NOT_FOUND.value();
    }

    @Cacheable(cacheNames = "links", key = "#chatId")
    public ListLinksResponse getLinks(long chatId) {
        ResponseEntity<ListLinksResponse> response = scrapperApiClient.getLinks(chatId);
        if (response.getStatusCode().is2xxSuccessful() && response.hasBody()) {
            return response.getBody();
        } else {
            log.error("Ошибка регистриции чата (id {}). HTTP status: {}", chatId, response.getStatusCode());
            throw new RuntimeException(
                    "Ошибка получения ссылок (chat id:  " + chatId + "). HTTP status: " + response.getStatusCode());
        }
    }

    @CacheEvict(cacheNames = "links", key = "#chatId")
    public ResponseEntity<LinkResponse> addLink(long chatId, AddLinkRequest linkRequest) {
        log.info("Добавление ссылки {} для чата {}", chatId, linkRequest.toString());
        try {
            return scrapperApiClient.addLink(chatId, linkRequest);
        } catch (HttpServerErrorException | HttpClientErrorException e) {
            log.error("Error occurred while adding link: {}", e.getResponseBodyAsString());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @CacheEvict(cacheNames = "links", key = "#chatId")
    public ResponseEntity<LinkResponse> removeLink(long chatId, RemoveLinkRequest request)
            throws HttpClientErrorException {
        log.info("Удаление ссылки {} для чата {}", request.link(), chatId);
        return scrapperApiClient.removeLink(chatId, request);
    }
}
