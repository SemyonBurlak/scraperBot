package backend.academy.scrapper.dao.jpa;

import backend.academy.scrapper.model.jpa.entity.SubscriptionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaSubscriptionDao extends JpaRepository<SubscriptionEntity, Long> {
    List<SubscriptionEntity> findByChatId(long chatId);

    List<SubscriptionEntity> findByLinkId(long linkId);

    SubscriptionEntity findByChatIdAndLinkId(long chatId, long linkId);
}
