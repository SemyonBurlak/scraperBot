package backend.academy.bot.component.command;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;

public interface Command {
    String commandName();

    String description();

    SendMessage handle(Update update);
}
