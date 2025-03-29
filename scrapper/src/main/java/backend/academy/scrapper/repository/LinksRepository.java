package backend.academy.scrapper.repository;

import backend.academy.scrapper.model.Link;
import java.util.Set;

public interface LinksRepository {
    long registerChat(long chatId);

    long removeChat(long chatId);

    boolean addLink(long chatId, Link link);

    Iterable<Link> getLinks(long chatId);
    // Временный костыль
    Set<Long> getChatIds();
}
