package backend.academy.scrapper.service.db;

import backend.academy.scrapper.model.Link;
import java.time.Instant;
import java.util.List;

public interface LinkService {
    boolean addLink(long chatId, Link link);

    boolean removeLink(long chatId, String url);

    boolean updateUpdatedAtByUrl(String url, Instant updatedAt);

    Link getLink(long id);

    Link getLink(String url);

    List<Link> getLinks(long chatId);

    List<Link> getLinks(long chatId, String tagName);

    List<Link> getAllLinks();

    List<Link> getLinksWithPagination(int pageNum, int pageSize);
}
