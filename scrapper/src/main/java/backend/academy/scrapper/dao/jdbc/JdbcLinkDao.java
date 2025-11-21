package backend.academy.scrapper.dao.jdbc;

import backend.academy.scrapper.dao.mapper.LinkDtoRowMapper;
import backend.academy.scrapper.model.dto.LinkDto;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@RequiredArgsConstructor
@Repository
@SuppressFBWarnings({"OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE", "SQL_INJECTION_JDBC"})
public class JdbcLinkDao {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Добавляет ссылку в базу данных или обновляет время обновления, если ссылка уже существует, и возвращает id
     * ссылки.
     *
     * @param url URL ссылки
     * @param updatedAt Время обновления
     * @return идентификатор ссылки
     */
    public long add(String url, Timestamp updatedAt) {
        String sql = "INSERT INTO links (url, updated_at) VALUES (?, ?) "
                + "ON CONFLICT (url) DO UPDATE SET updated_at = EXCLUDED.updated_at "
                + "RETURNING id";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(
                connection -> {
                    PreparedStatement ps = connection.prepareStatement(sql, new String[] {"id"});
                    ps.setString(1, url);
                    ps.setTimestamp(2, updatedAt);
                    return ps;
                },
                keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    public boolean removeById(long linkId) {
        String sql = "DELETE FROM links WHERE id = ?";
        return jdbcTemplate.update(sql, linkId) > 0;
    }

    public int removeByUrl(String url) {
        String sql = "DELETE FROM links WHERE url = ?";
        return jdbcTemplate.update(sql, url);
    }

    //  Удаляет ссылку из Links, если никто на нее больше не подписан
    public boolean removeIfSubscriptionNotExistsByUrl(String url) {
        String sql = "DELETE FROM links " + "WHERE url = ? "
                + "AND NOT EXISTS (SELECT 1 FROM subscriptions s WHERE s.link_id = links.id)";

        return jdbcTemplate.update(sql, url) > 0;
    }

    public LinkDto findById(long linkId) {
        String sql = "SELECT * FROM links WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, new LinkDtoRowMapper(), linkId);
    }

    public LinkDto findByUrl(String url) {
        String sql = "SELECT * FROM links WHERE url = ?";
        return jdbcTemplate.queryForObject(sql, new LinkDtoRowMapper(), url);
    }

    public List<LinkDto> findAll() {
        String sql = "SELECT * FROM links";
        return jdbcTemplate.query(sql, new LinkDtoRowMapper());
    }

    public List<LinkDto> findWithPagination(int pageNum, int pageSize) {
        String sql = "SELECT * FROM links ORDER BY id LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, new LinkDtoRowMapper(), pageSize, pageNum * pageSize);
    }

    public int updateUpdatedAt(String url, Timestamp updatedAt) {
        String sql = "UPDATE links SET  updated_at = ? WHERE url = ?";
        return jdbcTemplate.update(sql, updatedAt, url);
    }
}
