package backend.academy.scrapper.service.db;

import backend.academy.scrapper.model.Chat;
import java.util.List;

public interface ChatService {
    boolean registerChat(long chatId);

    boolean unregisterChat(long chatId);

    Chat getChat(long chatId);

    List<Chat> getChats(String url);
}
