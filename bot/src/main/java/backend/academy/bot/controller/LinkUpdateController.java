package backend.academy.bot.controller;

import backend.academy.common.model.ApiErrorResponse;
import backend.academy.common.model.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/update")
@RequiredArgsConstructor
@SuppressFBWarnings(value = "CRLF_INJECTION_LOGS", justification = "id is a Long and cannot contain CRLF characters")
public class LinkUpdateController {

    private final TelegramBot bot;

    @PostMapping
    public ResponseEntity<?> sendUpdate(@Validated @RequestBody LinkUpdate update) {
        log.info("Received update: {}", update.toString().replace("[\\r\\n]", " "));

        if (update.id() == null || update.url() == null) {
            return ResponseEntity.badRequest()
                    .body(new ApiErrorResponse(
                            "Incorrect request",
                            "400",
                            "InvalidDataException",
                            "ID and URL are mandatory",
                            new String[] {}));
        }

        for (long chatId : update.tgChatIds()) {
            bot.execute(new SendMessage(chatId, "Получено обновление: " + update.url() + update.description()));
        }

        return ResponseEntity.ok("Update sent...");
    }
}
