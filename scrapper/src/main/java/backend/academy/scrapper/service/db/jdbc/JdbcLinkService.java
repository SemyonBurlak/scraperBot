package backend.academy.scrapper.service.db.jdbc;

import backend.academy.scrapper.dao.jdbc.JdbcLinkDao;
import backend.academy.scrapper.dao.jdbc.JdbcSubscriptionDao;
import backend.academy.scrapper.dao.jdbc.JdbcSubscriptionTagDao;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.model.dto.LinkDto;
import backend.academy.scrapper.service.db.LinkService;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
public class JdbcLinkService implements LinkService {

    private final JdbcLinkDao linkDao;
    private final JdbcSubscriptionDao subscriptionDao;
    private final JdbcSubscriptionTagDao subscriptionTagDao;

    // TODO: добавить добавление тегов и фильтров
    @Override
    @Transactional
    public boolean addLink(long chatId, Link link) {
        return subscriptionDao.add(chatId, linkDao.add(link.url(), Timestamp.from(link.updatedAt()))) > 0;
    }

    @Override
    @Transactional
    public boolean removeLink(long chatId, String url) {
        boolean isSubscriptionDeleted = subscriptionDao.removeLinkByChatIdAndLinkUrl(chatId, url);
        linkDao.removeIfSubscriptionNotExistsByUrl(url);
        return isSubscriptionDeleted;
    }

    @Override
    public boolean updateUpdatedAtByUrl(String url, Instant updatedAt) {
        return linkDao.updateUpdatedAt(url, Timestamp.from(updatedAt)) > 0;
    }

    @Override
    public Link getLink(long id) {
        try {
            LinkDto dto = linkDao.findById(id);
            return new Link(dto.url(), List.of(), List.of(), dto.updatedAt().toInstant());
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public Link getLink(String url) {
        try {
            LinkDto dto = linkDao.findByUrl(url);
            return new Link(dto.url(), List.of(), List.of(), dto.updatedAt().toInstant());
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public List<Link> getLinks(long chatId) {
        return mapDtosToLinks(subscriptionDao.findLinksByChatId(chatId));
    }

    @Override
    public List<Link> getLinks(long chatId, String tagName) {
        return mapDtosToLinks(subscriptionTagDao.findLinksByChatIdAndTagName(chatId, tagName));
    }

    @Override
    public List<Link> getAllLinks() {
        return mapDtosToLinks(linkDao.findAll());
    }

    @Override
    public List<Link> getLinksWithPagination(int pageNum, int pageSize) {
        return mapDtosToLinks(linkDao.findWithPagination(pageNum, pageSize));
    }

    private List<Link> mapDtosToLinks(List<LinkDto> dtos) {
        return dtos.stream()
                .map(dto -> new Link(
                        dto.url(), List.of(), List.of(), dto.updatedAt().toInstant()))
                .collect(Collectors.toList());
    }
}
