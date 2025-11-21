package backend.academy.scrapper.controller;

import backend.academy.common.model.ApiErrorResponse;
import backend.academy.scrapper.service.db.ChatService;
import backend.academy.scrapper.service.db.LinkService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Контроллер для работы с чатами. */
@Slf4j
@RestController
@RequestMapping("/tg-chat")
@RequiredArgsConstructor
@SuppressFBWarnings(value = "CRLF_INJECTION_LOGS", justification = "id is a Long and cannot contain CRLF characters")
public class ChatController {

    private final LinkService linkService;
    private final ChatService chatService;

    /**
     * Регистрирует чат с указанным идентификатором.
     *
     * @param id идентификатор чата
     * @return успешный ответ при регистрации или ошибку в случае некорректного запроса
     */
    @PostMapping("/{id}")
    public ResponseEntity<?> registerChat(@PathVariable("id") Long id) {
        log.info("Попытка регистрации чата с id: {}", id);
        if (id == null || id < 0) {
            log.error("Некорректный id чата: {}", id);
            return buildErrorResponse(
                    "Некорректные параметры запроса",
                    "400",
                    "Bad request",
                    "ID null or lower than 0",
                    HttpStatus.BAD_REQUEST);
        }
        chatService.registerChat(id);
        log.info("Чат с id {} успешно зарегистрирован", id);
        return ResponseEntity.ok("Чат зарегистрирован");
    }

    /**
     * Удаляет чат по указанному идентификатору.
     *
     * @param id идентификатор чата
     * @return успешный ответ при удалении или ошибку, если чат не найден или параметры некорректны
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteChat(@PathVariable("id") Long id) {
        log.info("Попытка удаления чата с id: {}", id);
        if (id < 0) {
            log.error("Некорректный id чата: {}", id);
            return buildErrorResponse(
                    "Некорректные параметры запроса",
                    "400",
                    "Bad request",
                    "ID null or lower than 0",
                    HttpStatus.BAD_REQUEST);
        }

        if (linkService.getLinks(id) == null) {
            log.warn("Чат с id {} не найден", id);
            return buildErrorResponse(
                    "Ссылка не найдена",
                    "404",
                    "Not found",
                    "Chat with that id " + id + " not found",
                    HttpStatus.NOT_FOUND);
        }
        chatService.unregisterChat(id);
        log.info("Чат с id {} успешно удалён", id);
        return ResponseEntity.ok("Чат успешно удалён");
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
