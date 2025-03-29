package backend.academy.bot.component.command;

import backend.academy.bot.util.BotUtils;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class HelpCommand implements Command {
    @Override
    public String commandName() {
        return "/help";
    }

    @Override
    public String description() {
        return "List of available commands";
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = BotUtils.getChatId(update);
        log.info("Handling /help command for chat: {}", chatId);
        String helpText =
                """
            Available commands:
            /start (register new user)
            /help (list of available commands)
            /track (track new link)
            /untrack (untrack link)
            /list (list of tracked links)
            """;
        return new SendMessage(chatId, helpText);
    }
}
