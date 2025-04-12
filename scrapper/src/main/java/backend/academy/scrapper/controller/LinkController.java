package backend.academy.scrapper.controller;

import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.ApiErrorResponse;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import backend.academy.common.model.RemoveLinkRequest;
import backend.academy.common.model.Resource;
import backend.academy.common.util.UriParser;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.exception.InvalidParameterException;
import backend.academy.scrapper.exception.ResourceNotFoundException;
import backend.academy.scrapper.service.db.LinkService;
import backend.academy.scrapper.service.github.GitHubApiService;
import backend.academy.scrapper.service.stackoverflow.StackOverflowApiService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClientResponseException;


/**
 * Контроллер для управления ссылками, связанными с чатами.
 */
@Slf4j
@RestController
@RequestMapping("/links")
@RequiredArgsConstructor
@SuppressFBWarnings(value = "CRLF_INJECTION_LOGS", justification = "id is a Long and cannot contain CRLF characters")
public class LinkController {

    private final LinkService linkService;

    private final GitHubApiService gitHubApiService;
    private final StackOverflowApiService stackOverflowApiService;

    @GetMapping
    @ResponseBody
    public ResponseEntity<?> getLinks(@RequestHeader("Tg-Chat-Id") Long tgChatId) {
        log.info("Получение списка ссылок для чата с id: {}", tgChatId);
        try {
            List<Link> links = linkService.getLinks(tgChatId);
            List<LinkResponse> linkResponses = links.stream()
                .map(link -> new LinkResponse(tgChatId, link.url(), link.tags(), link.filters()))
                .collect(Collectors.toList());
            ListLinksResponse response = new ListLinksResponse(linkResponses, linkResponses.size());
            log.info("Найдено {} ссылок для чата {}", linkResponses.size(), tgChatId);
            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
        } catch (InvalidParameterException e) {
            log.error("Неверные параметры запроса при получении ссылок для чата {}: {}", tgChatId, e.getMessage());
            return buildErrorResponse(
                "Некорректные параметры запроса",
                "400",
                "InvalidParameterException",
                e.getMessage(),
                HttpStatus.BAD_REQUEST,
                e
            );
        }
    }


    @PostMapping
    @ResponseBody
    public ResponseEntity<?> addLink(@RequestHeader("Tg-Chat-Id") Long tgChatId,
                                     @Valid @RequestBody AddLinkRequest request) {
        log.info("Добавление ссылки '{}' для чата {}", request.link(), tgChatId);
        try {
            String url = request.link();
            Resource resource = UriParser.determineSupportedResource(url);
            if (resource == null) {
                throw new ResourceNotFoundException("Не удалось спарсить ссылку: " + url);
            }
            Instant lastCreationInstant = fetchLastCreationInstant(url, resource);
            boolean addedCount = linkService.addLink(tgChatId,
                new Link(url, request.tags(), request.filters(), lastCreationInstant));
            if (!addedCount) {
                log.info("Ссылка '{}' уже существует для чата {}", url, tgChatId);
            }
            LinkResponse response = new LinkResponse(tgChatId, url, request.tags(), request.filters());
            log.info("Ссылка '{}' успешно добавлена для чата {}", url, tgChatId);
            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
        } catch (ResourceNotFoundException e) {
            log.warn("Ресурс не найден для ссылки {}", request.link(), e);
            return buildErrorResponse(
                "Ресурс не найден",
                "404",
                "Not found",
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                e
            );
        } catch (InvalidParameterException e) {
            log.error("Неверные параметры запроса при добавлении ссылки для чата {}: {}", tgChatId, e.getMessage());
            return buildErrorResponse(
                "Некорректные параметры запроса",
                "400",
                "InvalidParameterException",
                e.getMessage(),
                HttpStatus.BAD_REQUEST,
                e
            );
        } catch (Exception e) {  // На случай непредвиденной ошибки
            log.error("Ошибка при добавлении ссылки для чата {}: {}", tgChatId, e.getMessage());
            return buildErrorResponse(
                "Ошибка при добавлении ссылки",
                "500",
                "InternalServerError",
                e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                e
            );
        }
    }

    @DeleteMapping
    @ResponseBody
    public ResponseEntity<?> removeLink(@RequestHeader("Tg-Chat-Id") Long tgChatId,
                                        @Valid @RequestBody RemoveLinkRequest request) {
        log.info("Удаление ссылки '{}' для чата {}", request.link(), tgChatId);
        try {
            boolean isRemoved = linkService.removeLink(tgChatId, request.link());
            if (!isRemoved) {
                throw new ResourceNotFoundException("Ссылка '" + request.link() + "' не найдена для чата " + tgChatId);
            }
            LinkResponse response = new LinkResponse(tgChatId, request.link(), List.of(), List.of());
            log.info("Ссылка '{}' успешно удалена для чата {}", request.link(), tgChatId);
            return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
        } catch (ResourceNotFoundException e) {
            log.error("Не найдена ссылка для удаления в чате {}: {}", tgChatId, e.getMessage());
            return buildErrorResponse(
                "Ссылка не найдена",
                "404",
                "ResourceNotFoundException",
                e.getMessage(),
                HttpStatus.NOT_FOUND,
                e
            );
        } catch (InvalidParameterException e) {
            log.error("Неверные параметры запроса при удалении ссылки для чата {}: {}", tgChatId, e.getMessage());
            return buildErrorResponse(
                "Некорректные параметры запроса",
                "400",
                "InvalidParameterException",
                e.getMessage(),
                HttpStatus.BAD_REQUEST,
                e
            );
        } catch (Exception e) {
            log.error("Ошибка при удалении ссылки для чата {}: {}", tgChatId, e.getMessage());
            return buildErrorResponse(
                "Ошибка при удалении ссылки",

                "500",
                "InternalServerError",
                e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                e
            );
        }
    }

    private Instant fetchLastCreationInstant(String url, Resource resource) {
        switch (resource) {
            case GITHUB:
                try {
                    Instant lastUpdate = gitHubApiService.getLastUpdateInstant(url);
                    log.info("GitHub ресурс {} обновлён в {}", url, lastUpdate);
                    return lastUpdate;
                } catch (WebClientResponseException.NotFound e) {
                    throw new ResourceNotFoundException("GitHub ресурс не найден для url: " + url);
                }
            case STACK_OVERFLOW:
                try {
                    Instant lastCreation = stackOverflowApiService.getLastCreationInstant(url);
                    log.info("Stack Overflow ресурс {} создан в {}", url, lastCreation);
                    return lastCreation;
                } catch (Exception e) {
                    throw new ResourceNotFoundException("Stack Overflow ресурс не найден для url: " + url);
                }
            default:
                throw new InvalidParameterException("Неподдерживаемый тип ресурса для url: " + url);
        }
    }


    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
        String message, String code, String title, String detail, HttpStatus status, Exception e) {
        ApiErrorResponse response = new ApiErrorResponse(message, code, title, detail, getStackTrace(e));
        return new ResponseEntity<>(response, status);
    }

    private String[] getStackTrace(Throwable e) {
        return Arrays.stream(e.getStackTrace())
            .map(StackTraceElement::toString)
            .toArray(String[]::new);
    }
}
