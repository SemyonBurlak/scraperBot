package backend.academy.scrapper.repository;

import backend.academy.scrapper.model.Link;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class InMemoryLinksRepository implements LinksRepository {

    private final Map<Long, List<Link>> chatIdToLinksMap = new HashMap<>();


    @Override
    public long registerChat(long chatId) {
        chatIdToLinksMap.put(chatId, new ArrayList<>());
        log.info(chatIdToLinksMap.toString());
        return chatId;
    }

    @Override
    public long removeChat(long chatId) {
        chatIdToLinksMap.remove(chatId);
        log.info(chatIdToLinksMap.toString());
        return chatId;
    }

    @Override
    public boolean addLink(long chatId, Link link) {
        if (!chatIdToLinksMap.containsKey(chatId)) {
            registerChat(chatId);
        }
        return chatIdToLinksMap.get(chatId).add(link);
    }

    @Override
    public Iterable<Link> getLinks(long chatId) {
        return chatIdToLinksMap.getOrDefault(chatId, List.of());
    }


    @Override
    public Set<Long> getChatIds() {
        return chatIdToLinksMap.keySet();
    }
}
