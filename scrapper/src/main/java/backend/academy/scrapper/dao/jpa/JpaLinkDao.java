package backend.academy.scrapper.dao.jpa;

import backend.academy.scrapper.model.jpa.entity.LinkEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaLinkDao extends JpaRepository<LinkEntity, Long> {
    LinkEntity findByUrl(String url);
}
