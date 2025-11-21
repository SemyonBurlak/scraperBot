package backend.academy.bot.component;

import backend.academy.bot.component.command.Command;
import backend.academy.bot.util.BotUtils;
import com.pengrad.telegrambot.ExceptionHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.TelegramException;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import com.pengrad.telegrambot.response.SendResponse;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class Bot implements UpdatesListener, ExceptionHandler {

    private final TelegramBot bot;
    private final UpdatesHandler updatesHandler;
    private final Counter userMessagesCounter;

    public Bot(@Autowired TelegramBot bot, @Autowired UpdatesHandler updatesHandler, MeterRegistry meterRegistry) {
        this.bot = bot;
        this.updatesHandler = updatesHandler;

        this.userMessagesCounter = Counter.builder("user_messages_total")
                .description("Количество сообщений, полученных ботом")
                .register(meterRegistry);

        bot.setUpdatesListener(this, this);

        List<BotCommand> commands = new ArrayList<>();
        log.info("Setting up bot commands...");

        for (Command command : updatesHandler.commands()) {
            log.info("Adding command: {} - {}", command.commandName(), command.description());
            commands.add(new BotCommand(command.commandName(), command.description()));
        }

        BaseResponse response = bot.execute(new SetMyCommands(commands.toArray(new BotCommand[0])));
        if (response.isOk()) {
            log.info("Commands successfully set");
        } else {
            log.error("Failed to set commands: {}", response.description());
        }
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {

            userMessagesCounter.increment();

            long chatId = BotUtils.getChatId(update);
            String messageText = BotUtils.getMessage(update);
            log.info("Received message (chat id: {}): {}", chatId, messageText);

            if (update.message() != null && update.message().text() != null) {
                SendMessage sendMessage = updatesHandler.handle(update);
                SendResponse sendResponse = bot.execute(sendMessage);
                if (!sendResponse.isOk()) {
                    log.error("Error sending response to chat {}: {}", chatId, sendResponse.description());
                } else {
                    log.debug("Response sent successfully to chat: {}", chatId);
                }
            } else {
                log.warn("Update received without a valid message for chat id: {}", chatId);
            }
        }
        return CONFIRMED_UPDATES_ALL;
    }

    @Override
    public void onException(TelegramException e) {
        log.error("TelegramException encountered: ", e);
    }
}
