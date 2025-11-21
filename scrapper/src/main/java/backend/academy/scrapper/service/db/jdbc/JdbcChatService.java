package backend.academy.scrapper.service.db.jdbc;

import backend.academy.scrapper.dao.jdbc.JdbcChatDao;
import backend.academy.scrapper.model.Chat;
import backend.academy.scrapper.service.db.ChatService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
public class JdbcChatService implements ChatService {

    private final JdbcChatDao chatDao;

    @Override
    public boolean registerChat(long chatId) {
        return chatDao.add(chatId);
    }

    @Override
    public boolean unregisterChat(long chatId) {
        return chatDao.remove(chatId);
    }

    @Override
    public Chat getChat(long chatId) {
        return new Chat(chatDao.findById(chatId).id());
    }

    @Override
    public List<Chat> getChats(String url) {
        return chatDao.findByUrl(url).stream().map(dto -> new Chat(dto.id())).collect(Collectors.toList());
    }
}
