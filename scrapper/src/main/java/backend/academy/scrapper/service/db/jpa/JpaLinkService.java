package backend.academy.scrapper.service.db.jpa;

import backend.academy.scrapper.dao.jpa.JpaLinkDao;
import backend.academy.scrapper.dao.jpa.JpaSubscriptionDao;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.model.jpa.entity.LinkEntity;
import backend.academy.scrapper.model.jpa.entity.SubscriptionEntity;
import backend.academy.scrapper.service.db.LinkService;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.access-type", havingValue = "ORM")
public class JpaLinkService implements LinkService {

    private final JpaLinkDao linkDao;
    private final JpaSubscriptionDao subscriptionDao;

    @Override
    public boolean addLink(long chatId, Link link) {

        if (linkDao.findByUrl(link.url()) != null) {
            return false;
        }

        LinkEntity linkEntity = LinkEntity.builder()
                .url(link.url())
                .updatedAt(LocalDateTime.ofInstant(link.updatedAt(), ZoneOffset.UTC))
                .build();

        linkDao.save(linkEntity);

        if (subscriptionDao.findByChatIdAndLinkId(chatId, linkEntity.id()) != null) {
            return false;
        }

        SubscriptionEntity subscription = SubscriptionEntity.builder()
                .chatId(chatId)
                .linkId(linkEntity.id())
                .createdAt(LocalDateTime.now(ZoneId.of("UTC")))
                .build();
        subscriptionDao.save(subscription);
        return true;
    }

    @Override
    public boolean removeLink(long chatId, String url) {
        if (linkDao.findByUrl(url) == null) {
            return false;
        }

        LinkEntity linkEntity = linkDao.findByUrl(url);

        linkDao.delete(linkEntity);

        return removeSubscription(chatId, linkEntity.id());
    }

    private boolean removeSubscription(long chatId, long linkId) {
        SubscriptionEntity subscription = subscriptionDao.findByChatIdAndLinkId(chatId, linkId);
        if (subscription == null) {
            return false;
        }

        // TODO: удаление тегов и фильтров

        subscriptionDao.delete(subscription);
        return true;
    }

    @Override
    public boolean updateUpdatedAtByUrl(String url, Instant updatedAt) {
        LinkEntity linkEntity = linkDao.findByUrl(url);
        if (linkEntity == null) {
            return false;
        }

        linkEntity.updatedAt(LocalDateTime.ofInstant(updatedAt, ZoneOffset.UTC));

        linkDao.save(linkEntity);
        return true;
    }

    @Override
    public Link getLink(long id) {
        return linkDao.findById(id).map(this::mapEntityToLink).orElse(null);
    }

    @Override
    public Link getLink(String url) {
        LinkEntity linkEntity = linkDao.findByUrl(url);
        return linkEntity == null ? null : mapEntityToLink(linkEntity);
    }

    @Override
    public List<Link> getLinks(long chatId) {
        List<SubscriptionEntity> subscriptionEntities = subscriptionDao.findByChatId(chatId);
        return subscriptionEntities.stream()
                .map(sub -> linkDao.findById(sub.linkId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(this::mapEntityToLink)
                .toList();
    }

    @Override
    public List<Link> getLinks(long chatId, String tagName) {
        return List.of();
    }

    @Override
    public List<Link> getAllLinks() {
        return List.of();
    }

    @Override
    public List<Link> getLinksWithPagination(int pageNum, int pageSize) {
        return linkDao.findAll(PageRequest.of(pageNum, pageSize)).getContent().stream()
                .map(this::mapEntityToLink)
                .toList();
    }

    private Link mapEntityToLink(LinkEntity entity) {
        return new Link(entity.url(), List.of(), List.of(), entity.updatedAt().toInstant(ZoneOffset.UTC));
    }
}
