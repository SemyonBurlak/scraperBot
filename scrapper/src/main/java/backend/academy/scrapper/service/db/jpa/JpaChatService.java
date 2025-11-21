package backend.academy.scrapper.service.db.jpa;

import backend.academy.scrapper.dao.jpa.JpaChatDao;
import backend.academy.scrapper.dao.jpa.JpaLinkDao;
import backend.academy.scrapper.dao.jpa.JpaSubscriptionDao;
import backend.academy.scrapper.model.Chat;
import backend.academy.scrapper.model.jpa.entity.ChatEntity;
import backend.academy.scrapper.model.jpa.entity.LinkEntity;
import backend.academy.scrapper.model.jpa.entity.SubscriptionEntity;
import backend.academy.scrapper.service.db.ChatService;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
public class JpaChatService implements ChatService {

    private final JpaChatDao jpaChatDao;
    private final JpaSubscriptionDao jpaSubscriptionDao;
    private final JpaLinkDao jpaLinkDao;

    @Override
    public boolean registerChat(long chatId) {

        if (jpaChatDao.existsById(chatId)) {
            return false;
        }

        ChatEntity chat = new ChatEntity();

        chat.id(chatId);

        jpaChatDao.save(chat);

        return true;
    }

    @Override
    public boolean unregisterChat(long chatId) {

        if (!jpaChatDao.existsById(chatId)) {
            return false;
        }

        // каскадное удаление подписок
        jpaSubscriptionDao.deleteAll(jpaSubscriptionDao.findByChatId(chatId));

        jpaChatDao.deleteById(chatId);

        return true;
    }

    @Override
    public Chat getChat(long chatId) {

        if (!jpaChatDao.existsById(chatId)) {
            return null;
        }

        return new Chat(chatId);
    }

    @Override
    public List<Chat> getChats(String url) {
        LinkEntity link = jpaLinkDao.findByUrl(url);

        if (link == null) {
            return List.of();
        }

        List<SubscriptionEntity> subscriptions = jpaSubscriptionDao.findByLinkId(link.id());

        return subscriptions.stream()
                .map(sub -> jpaChatDao.findById(sub.chatId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(chat -> new Chat(chat.id()))
                .collect(Collectors.toList());
    }
}
