package backend.academy.bot.component.command;

import backend.academy.bot.service.BotService;
import backend.academy.bot.util.BotUtils;
import backend.academy.bot.util.UriParser;
import backend.academy.common.model.RemoveLinkRequest;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URISyntaxException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@RequiredArgsConstructor
@Component
@Slf4j
public class UntrackCommand implements Command {

    private final BotService botService;

    @Override
    public String commandName() {
        return "/untrack";
    }

    @Override
    public String description() {
        return "Untrack command";
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = BotUtils.getChatId(update);
        List<String> arguments = BotUtils.getArguments(update);
        if (arguments.size() != 1) {
            return new SendMessage(chatId, "Wrong format. Use /untrack <URL> ");
        }
        String url = arguments.getFirst();
        try {
            UriParser.parseUri(url);
        } catch (URISyntaxException e) {
            log.warn("URISyntaxException для чата {}: {}", chatId, url);
            return new SendMessage(chatId, "Неверный формат URL");
        }
        try {
            botService.removeLink(chatId, new RemoveLinkRequest(url));
        } catch (HttpClientErrorException e) {
            log.warn("HTTP 4xx ошибка {}: status={}, body={}",
                chatId, e.getStatusCode(), e.getResponseBodyAsString());
            return new SendMessage(chatId, "Link " + url + " not found");
        }

        return new SendMessage(chatId, "Удалена ссылка: " + url);
    }

}
