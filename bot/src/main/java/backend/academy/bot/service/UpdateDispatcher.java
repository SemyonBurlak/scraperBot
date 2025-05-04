package backend.academy.bot.service;

import backend.academy.common.model.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class UpdateDispatcher {

    private final TelegramBot bot;

    public void dispatch(LinkUpdate update) {
        log.info("Received update: {}", update.toString().replace("[\\r\\n]", " "));

        for (long chatId : update.tgChatIds()) {
            bot.execute(new SendMessage(chatId, "Получено обновление: " + update.url() + update.description()));
        }
    }
}
