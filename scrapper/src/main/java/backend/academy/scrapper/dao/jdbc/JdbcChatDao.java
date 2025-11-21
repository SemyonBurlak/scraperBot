package backend.academy.scrapper.dao.jdbc;

import backend.academy.scrapper.dao.mapper.ChatDtoRowMapper;
import backend.academy.scrapper.model.dto.ChatDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@RequiredArgsConstructor
@Repository
public class JdbcChatDao {

    private final JdbcTemplate jdbcTemplate;

    public boolean add(long chatId) {
        String sql = "INSERT INTO chats (id) VALUES (?) ON CONFLICT DO NOTHING";
        return jdbcTemplate.update(sql, chatId) > 0;
    }

    public boolean remove(long chatId) {
        String sql = "DELETE FROM chats WHERE id = ?";
        return jdbcTemplate.update(sql, chatId) > 0;
    }

    public ChatDto findById(long chatId) {
        String sql = "SELECT * FROM chats WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, new ChatDtoRowMapper());
    }

    public List<ChatDto> findAll() {
        String sql = "SELECT * FROM chats";
        return jdbcTemplate.query(sql, new ChatDtoRowMapper());
    }

    public List<ChatDto> findByUrl(String url) {
        String sql =
                """
        SELECT c.id, c.created_at
        FROM chats c
        JOIN subscriptions s ON c.id = s.chat_id
        JOIN links l ON s.link_id = l.id
        WHERE l.url = ?
        """;

        return jdbcTemplate.query(sql, new ChatDtoRowMapper(), url);
    }
}
