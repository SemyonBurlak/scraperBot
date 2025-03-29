package backend.academy.bot.util;

import com.pengrad.telegrambot.model.Update;
import java.util.List;

public class BotUtils {
    public static long getChatId(Update update) {
        return update.message().chat().id();
    }

    public static String getMessage(Update update) {
        return update.message().text();
    }

    public static String getCommand(Update update) {
        String command = getMessage(update);
        return command.split("\\s+")[0].trim();
    }

    public static List<String> getArguments(Update update) {
        String command = getMessage(update);
        try {
            return List.of(command.split("\\s+")).subList(1, command.split("\\s+").length);
        } catch (IndexOutOfBoundsException e) {
            return List.of();
        }
    }
}
