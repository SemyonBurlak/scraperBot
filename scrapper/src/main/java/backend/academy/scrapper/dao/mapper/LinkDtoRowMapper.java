package backend.academy.scrapper.dao.mapper;

import backend.academy.scrapper.model.dto.LinkDto;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class LinkDtoRowMapper implements RowMapper<LinkDto> {

    private static final String ID = "id";
    private static final String URL = "url";
    private static final String UPDATED_AT = "updated_at";
    private static final String CREATED_AT = "created_at";

    @Override
    public LinkDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        long id = rs.getLong(ID);
        String url = rs.getString(URL);
        Timestamp updatedAt = rs.getTimestamp(UPDATED_AT);
        Timestamp createdAt = rs.getTimestamp(CREATED_AT);
        return new LinkDto(id, url, updatedAt, createdAt);
    }
}
