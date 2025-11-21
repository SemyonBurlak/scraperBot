package backend.academy.scrapper.dao.jdbc;

import backend.academy.scrapper.dao.mapper.ChatDtoRowMapper;
import backend.academy.scrapper.dao.mapper.LinkDtoRowMapper;
import backend.academy.scrapper.model.dto.ChatDto;
import backend.academy.scrapper.model.dto.LinkDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@RequiredArgsConstructor
@Repository
public class JdbcSubscriptionDao {

    private final JdbcTemplate jdbcTemplate;

    public int add(long chatId, long linkId) {
        String sql = "INSERT INTO subscriptions (chat_id, link_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        return jdbcTemplate.update(sql, chatId, linkId);
    }

    public int removeLinkByChatIdAndLinkId(long chatId, long linkId) {
        String sql = "DELETE FROM subscriptions WHERE chat_id = ? AND link_id = ?";
        return jdbcTemplate.update(sql, chatId, linkId);
    }

    public boolean removeLinkByChatIdAndLinkUrl(long chatId, String url) {
        String sql =
                """
            DELETE FROM subscriptions s
                   USING links l
                   WHERE s.link_id = l.id
                     AND s.chat_id = ?
                     AND l.url = ?
            """;
        return jdbcTemplate.update(sql, chatId, url) > 0;
    }

    public List<LinkDto> findLinksByChatId(long chatId) {
        String sql =
                """
            SELECT l.id, l.url, l.updated_at, l.created_at
            FROM links l
                JOIN subscriptions s ON l.id = s.link_id
            WHERE s.chat_id = ?
            """;
        return jdbcTemplate.query(sql, new LinkDtoRowMapper(), chatId);
    }

    public List<ChatDto> findChatsByLinkId(long linkId) {
        String sql =
                "SELECT c.id, c.created_at FROM chats c JOIN subscriptions s on c.id = s.link_id WHERE s.link_id = ?";
        return jdbcTemplate.query(sql, new ChatDtoRowMapper(), linkId);
    }
}
