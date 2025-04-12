package backend.academy.scrapper.dao.jpa;

import backend.academy.scrapper.model.jpa.entity.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaChatDao extends JpaRepository<ChatEntity, Long> {
}
