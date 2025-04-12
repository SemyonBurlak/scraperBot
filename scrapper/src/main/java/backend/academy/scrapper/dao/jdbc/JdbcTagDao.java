package backend.academy.scrapper.dao.jdbc;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

@RequiredArgsConstructor
@Repository
public class JdbcTagDao {

    private final JdbcTemplate jdbcTemplate;

    public int add(String name) {
        String sql = "INSERT INTO tags (name) VALUES (?)";
        return jdbcTemplate.update(sql, name);
    }

    public int removeById(long tagId) {
        String sql = "DELETE FROM tags WHERE id = ?";
        return jdbcTemplate.update(sql, tagId);
    }

    public int removeByName(String name) {
        String sql = "DELETE FROM tags WHERE name = ?";
        return jdbcTemplate.update(sql, name);
    }
}
