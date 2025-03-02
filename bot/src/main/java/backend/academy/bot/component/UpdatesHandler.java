package backend.academy.bot.component;

import backend.academy.bot.component.command.Command;
import backend.academy.bot.model.State;
import backend.academy.bot.service.BotService;
import backend.academy.bot.service.StatesService;
import backend.academy.bot.util.BotUtils;
import backend.academy.bot.util.UriParser;
import backend.academy.common.model.AddLinkRequest;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.validation.constraints.NotNull;
import java.net.URISyntaxException;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Getter
@RequiredArgsConstructor
@Slf4j
@Component
public class UpdatesHandler {

    private final List<? extends Command> commands;
    private final BotService botService;
    private final StatesService statesService;

    public SendMessage handle(Update update) {
        long chatId = BotUtils.getChatId(update);
        log.info("Обработка обновления для чата {}", chatId);
        State state = statesService.getState(chatId);
        if (state == null) {
            log.debug("Состояние чата {} не найдена. Поиск команд.", chatId);
            for (Command command : commands) {
                if (BotUtils.getCommand(update).equals(command.commandName())) {
                    log.info("Команда {} найдена для чата {}", command.commandName(), chatId);
                    return command.handle(update);
                }
            }
            log.warn("Команда не найдена для чата {}", chatId);
            return new SendMessage(chatId, "Команда не найдена");
        }
        return handleCurrState(update, state);
    }

    private SendMessage handleCurrState(Update update, @NotNull State state) {
        SendMessage sendMessage;
        final long chatId = BotUtils.getChatId(update);
        switch (state.stateEnum()) {
            case WAITING_FOR_URL -> {
                log.info("Состояние WAITING_FOR_URL для чата {}", chatId);
                sendMessage = handleUrl(update, state);
            }
            case WAITING_FOR_TAGS -> {
                log.info("Состояние WAITING_FOR_TAGS для чата {}", chatId);
                sendMessage = handleTags(update, state);
            }
            case WAITING_FOR_FILTERS -> {
                log.info("Состояние WAITING_FOR_FILTERS для чата {}", chatId);
                sendMessage = handleFilters(update, state);
            }
            default -> {
                log.error("Неизвестное состояние {} для чата {}", state.stateEnum(), chatId);
                statesService.removeState(chatId);
                sendMessage = new SendMessage(chatId, "Неизвестное состояние. Попробуйте ввести команду еще раз.");
            }
        }
        return sendMessage;
    }

    private SendMessage handleUrl(Update update, @NotNull State state) {
        long chatId = BotUtils.getChatId(update);
        String message = BotUtils.getMessage(update);
        log.debug("Обработка URL для чата {}. Полученное сообщение: {}", chatId, message);

        if (message.split("\\s").length != 1) {
            log.warn("Неверный формат ссылки {}: {}", chatId, message);
            return new SendMessage(chatId, "Неверный формат ссылки");
        }

        String uri = message.split("\\s")[0];

        try {
            UriParser.parseUri(uri);
            log.info("URI успешно спарсен {} для чата {}", uri, chatId);
        } catch (URISyntaxException e) {
            log.warn("URISyntaxException для чата {}: {}", chatId, uri, e);
            return new SendMessage(
                chatId,
                "Неверный формат ссылки. Убедитесь, что ссылка ведет на обсуждение StacOverflow или репозиторий GitHub"
            );
        }

        state.uri(uri);
        state.stateEnum(StateEnum.WAITING_FOR_TAGS);
        log.debug("Transitioning state to WAITING_FOR_TAGS for chat {}", chatId);
        return new SendMessage(chatId, "Enter tags");
    }

    private SendMessage handleTags(Update update, State state) {
        long chatId = BotUtils.getChatId(update);
        String message = BotUtils.getMessage(update);
        log.debug("Обработка тегов для чата {}... Полученное сообщение: {}", chatId, message);

        List<String> tags = List.of(message.split("\\s"));

        state.tags(tags);
        state.stateEnum(StateEnum.WAITING_FOR_FILTERS);
        log.info("Установлены теги для чата {}", chatId);
        return new SendMessage(chatId, "Введите фильтры.");
    }

    private SendMessage handleFilters(Update update, State state) {
        long chatId = BotUtils.getChatId(update);
        String message = BotUtils.getMessage(update);
        log.debug("Обработка фильтров для чата {}... Полученное сообщение: {}", chatId, message);

        String[] pairs = message.split("\\s");

        state.filters(List.of(pairs));
        log.info("Установлены фильтры для чата {}: {}", chatId, pairs);

        AddLinkRequest addLinkRequest = new AddLinkRequest(state.uri(), state.tags(), state.filters());

        try {
            botService.addLink(chatId, addLinkRequest);
        } catch (HttpClientErrorException e) {
            log.warn("HTTP 4xx ошибка {}: status={}, body={}",
                chatId, e.getStatusCode(), e.getResponseBodyAsString());
            return new SendMessage(chatId, "Ошибка при добавлении ссылки " + addLinkRequest.link() + ".");
        }
        log.info("Добавлена ссылка для чата {}: {}", chatId, addLinkRequest.link());

        String stringBuilder = "Добавлена ссылка: \n" +
            "URL: " + addLinkRequest.link() + "\n" +
            "Теги: " + addLinkRequest.tags() + "\n" +
            "Фильтры: " + addLinkRequest.filters() + "\n";

        statesService.removeState(chatId);
        log.debug("Удалено состояние для чата {}", chatId);

        return new SendMessage(chatId, stringBuilder.trim());
    }
}
