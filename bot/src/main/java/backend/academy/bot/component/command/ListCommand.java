package backend.academy.bot.component.command;

import backend.academy.bot.service.BotService;
import backend.academy.bot.util.BotUtils;
import backend.academy.common.model.ListLinksResponse;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class ListCommand implements Command {

    private final BotService botService;

    @Override
    public String commandName() {
        return "/list";
    }

    @Override
    public String description() {
        return "Show all tracked links";
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = BotUtils.getChatId(update);
        log.info("Processing /list command for chat: {}", chatId);
        ListLinksResponse links = botService.getLinks(chatId);

        if (links.size() == 0) {
            log.info("No tracked links found for chat: {}", chatId);
            return new SendMessage(chatId, "There are no tracked links yet");
        }

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Your tracked links:\n");

        for (int i = 0; i < links.size(); i++) {
            stringBuilder
                    .append(i + 1)
                    .append(". ")
                    .append(links.links().get(i).url())
                    .append("\n");
        }

        log.info("Completed processing /list command for chat: {}. Total links: {}", chatId, links.size());
        return new SendMessage(chatId, stringBuilder.toString());
    }
}
