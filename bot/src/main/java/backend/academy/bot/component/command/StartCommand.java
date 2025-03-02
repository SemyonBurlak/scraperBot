package backend.academy.bot.component.command;

import backend.academy.bot.service.BotService;
import backend.academy.bot.util.BotUtils;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@Slf4j
@Component
public class StartCommand implements Command {

    private final BotService service;

    @Override
    public String commandName() {
        return "/start";
    }

    @Override
    public String description() {
        return "Register new user";
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = BotUtils.getChatId(update);
        log.info("Handling /start command for chat: {}", chatId);
        String message;
        if (!service.isChatRegistered(chatId)) {
            service.registerChat(chatId);
            log.info("Chat {} successfully registered.", chatId);
            message = "Welcome to LinkTrackerBot!";
        } else {
            log.info("Chat {} is already registered.", chatId);
            message = "Hello!";
        }
        return new SendMessage(chatId, message);
    }
}
