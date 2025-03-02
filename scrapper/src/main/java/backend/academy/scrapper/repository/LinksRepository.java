package backend.academy.scrapper.repository;

import backend.academy.scrapper.model.Link;

public interface LinksRepository {
    long registerChat(long chatId);
    long removeChat(long chatId);
    boolean addLink(long chatId, Link link);
    Iterable<Link> getLinks(long chatId);
}
