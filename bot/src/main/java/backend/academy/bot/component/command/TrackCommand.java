package backend.academy.bot.component.command;

import backend.academy.bot.component.StateEnum;
import backend.academy.bot.model.State;
import backend.academy.bot.service.StatesService;
import backend.academy.bot.util.BotUtils;
import backend.academy.common.model.Resource;
import backend.academy.common.util.UriParser;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URISyntaxException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TrackCommand implements Command {

    private final StatesService statesService;

    @Override
    public String commandName() {
        return "/track";
    }

    @Override
    public String description() {
        return "Track new link";
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = BotUtils.getChatId(update);
        log.info("Processing /track command for chat: {}", chatId);

        if (BotUtils.getArguments(update).isEmpty()
            || BotUtils.getArguments(update).size() != 1) {
            log.warn("No valid URL argument provided in /track command for chat: {}", chatId);
            statesService.setState(chatId, new State(StateEnum.WAITING_FOR_URL));
            return new SendMessage(chatId, "Enter URL");
        }

        String uri = BotUtils.getArguments(update).getFirst();
        log.debug("Received URL argument: {} for chat: {}", uri, chatId);

        Resource resource = UriParser.determineSupportedResource(uri);
        if (resource == null) {
            log.error("Invalid URL format provided in /track command for chat {}: {}", chatId, uri);
            return new SendMessage(chatId, "Invalid URL format");
        }
        log.info("Parsed URL {} successfully for chat: {}", uri, chatId);
        statesService.setState(chatId, new State(StateEnum.WAITING_FOR_TAGS));
        statesService.getState(chatId).uri(uri);
        log.debug("State updated to WAITING_FOR_TAGS with URI {} for chat: {}", uri, chatId);
        return new SendMessage(chatId, "Enter tags for URL: " + uri);

    }
}
