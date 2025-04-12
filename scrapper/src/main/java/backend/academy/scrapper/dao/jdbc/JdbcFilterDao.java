package backend.academy.scrapper.dao.jdbc;

import backend.academy.scrapper.model.dto.FilterEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@RequiredArgsConstructor
@Repository
public class JdbcFilterDao {

    private final JdbcTemplate jdbcTemplate;

    public int add(FilterEnum key, String value) {
        String sql = "INSERT INTO filters (filter_key, filter_value) VALUES (?, ?)";
        return jdbcTemplate.update(sql, key, value);
    }

    public int removeById(long filterId) {
        String sql = "DELETE FROM filters WHERE id = ?";
        return jdbcTemplate.update(sql, filterId);
    }
}
