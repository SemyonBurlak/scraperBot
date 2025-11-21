package backend.academy.scrapper.dao.jdbc;

import backend.academy.scrapper.dao.mapper.LinkDtoRowMapper;
import backend.academy.scrapper.model.dto.LinkDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@RequiredArgsConstructor
@Repository
public class JdbcSubscriptionTagDao {

    private final JdbcTemplate jdbcTemplate;

    public int add(long subscriptionId, long tagId) {
        String sql = "INSERT INTO subscription_tags (subscription_id, tag_id) VALUES (?, ?)";
        return jdbcTemplate.update(sql, subscriptionId, tagId);
    }

    public int remove(long subscriptionId, String tagName) {
        String sql = "DELETE FROM subscription_tags WHERE subscription_id = ? AND tag_id = ?";
        return jdbcTemplate.update(sql, subscriptionId, tagName);
    }

    public List<LinkDto> findLinksByChatIdAndTagName(long chatId, String tagName) {
        String sql = "SELECT l.id, l.url, l.updated_at, l.created_at " + "FROM links l "
                + "JOIN subscriptions s ON l.id = s.link_id "
                + "JOIN subscription_tags st ON s.id = st.subscription_id "
                + "JOIN tags t ON st.tag_id = t.id "
                + "WHERE s.chat_id = ? AND t.name = ?";
        return jdbcTemplate.query(sql, new LinkDtoRowMapper(), chatId, tagName);
    }
}
