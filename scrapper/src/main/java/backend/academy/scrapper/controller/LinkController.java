package backend.academy.scrapper.controller;

import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.ApiErrorResponse;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import backend.academy.common.model.RemoveLinkRequest;
import backend.academy.scrapper.service.LinksService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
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

/** Контроллер для управления ссылками, связанными с чатами. */
@Slf4j
@RestController
@RequestMapping("/links")
@RequiredArgsConstructor
@SuppressFBWarnings(value = "CRLF_INJECTION_LOGS", justification = "id is a Long and cannot contain CRLF characters")
public class LinkController {

    private final LinksService linksService;

    /**
     * Возвращает список ссылок для указанного чата.
     *
     * @param tgChatId идентификатор чата, передаваемый в заголовке "Tg-Chat-Id"
     * @return список ссылок в формате JSON или сообщение об ошибке при некорректном запросе
     */
    @GetMapping
    @ResponseBody
    public ResponseEntity<?> getLinks(@RequestHeader("Tg-Chat-Id") Long tgChatId) {
        log.info("Получение ссылок для чата с id: {}", tgChatId);
        if (tgChatId < 0) {
            log.error("Некорректный Tg-Chat-Id: {}", tgChatId);
            return buildErrorResponse(
                    "Некорректные параметры запроса",
                    "400",
                    "Bad request",
                    "ID null or lower than 0",
                    HttpStatus.BAD_REQUEST);
        }
        ListLinksResponse response = linksService.getLinks(tgChatId);
        log.info(
                "Найдено ссылок: {} для чата с id: {}",
                response != null ? response.links().size() : 0,
                tgChatId);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(response);
    }

    /**
     * Добавляет новую ссылку для указанного чата.
     *
     * @param tgChatId идентификатор чата, передаваемый в заголовке "Tg-Chat-Id"
     * @param request объект запроса, содержащий данные ссылки
     * @return объект добавленной ссылки или сообщение об ошибке при некорректном запросе
     */
    @PostMapping
    @ResponseBody
    public ResponseEntity<?> addLink(@RequestHeader("Tg-Chat-Id") Long tgChatId, @RequestBody AddLinkRequest request) {
        log.info("Добавление ссылки для чата с id: {}. Запрос: {}", tgChatId, request);
        if (tgChatId < 0) {
            log.error("Некорректный Tg-Chat-Id: {}", tgChatId);
            return buildErrorResponse(
                    "Некорректные параметры запроса",
                    "400",
                    "Bad request",
                    "ID null or lower than 0",
                    HttpStatus.BAD_REQUEST);
        }
        LinkResponse response = linksService.addLink(tgChatId, request);
        log.info("Ссылка {} успешно добавлена для чата с id: {}", request.link(), tgChatId);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(response);
    }

    /**
     * Удаляет ссылку для указанного чата.
     *
     * @param tgChatId идентификатор чата, передаваемый в заголовке "Tg-Chat-Id"
     * @param request объект запроса, содержащий данные ссылки для удаления
     * @return объект удалённой ссылки или сообщение об ошибке, если ссылка или чат не найдены
     */
    @DeleteMapping
    @ResponseBody
    public ResponseEntity<?> removeLink(
            @RequestHeader("Tg-Chat-Id") Long tgChatId, @RequestBody RemoveLinkRequest request) {
        log.info("Удаление ссылки для чата с id: {}. Запрос: {}", tgChatId, request);
        if (tgChatId == null || tgChatId < 0) {
            log.error("Некорректный Tg-Chat-Id: {}", tgChatId);
            return buildErrorResponse(
                    "Некорректные параметры запроса",
                    "400",
                    "Bad request",
                    "ID null or lower than 0",
                    HttpStatus.BAD_REQUEST);
        }

        if (request == null || request.link() == null) {
            log.error("Некорректный запрос на удаление ссылки: {}", request);
            return buildErrorResponse(
                    "Некорректные параметры запроса", "400", "Bad request", "Request is null", HttpStatus.BAD_REQUEST);
        }

        if (linksService.getLinks(tgChatId) == null) {
            log.warn("Чат с id {} не найден", tgChatId);
            return buildErrorResponse(
                    "Ссылка не найдена",
                    "404",
                    "Not found",
                    "Chat with that id " + tgChatId + " not found",
                    HttpStatus.NOT_FOUND);
        }
        LinkResponse linkResponse = linksService.removeLink(tgChatId, request.link());
        if (linkResponse == null) {
            log.warn("Ссылка {} не найдена для чата с id: {}", request.link(), tgChatId);
            return buildErrorResponse(
                    "Ссылка не найдена",
                    "404",
                    "Not found",
                    "Link not found for chat id " + tgChatId,
                    HttpStatus.NOT_FOUND);
        }
        log.info("Ссылка {} успешно удалена для чата с id: {}", request.link(), tgChatId);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(linkResponse);
    }

    /**
     * Создаёт и возвращает ResponseEntity с объектом ApiErrorResponse.
     *
     * @param message описание ошибки
     * @param code код ошибки
     * @param title заголовок ошибки
     * @param detail подробности ошибки
     * @param status HTTP-статус
     * @return ResponseEntity с объектом ApiErrorResponse
     */
    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
            String message, String code, String title, String detail, HttpStatus status) {
        ApiErrorResponse response = new ApiErrorResponse(message, code, title, detail, new String[] {});
        return new ResponseEntity<>(response, status);
    }
}
