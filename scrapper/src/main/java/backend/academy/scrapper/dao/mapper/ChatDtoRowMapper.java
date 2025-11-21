package backend.academy.scrapper.dao.mapper;

import backend.academy.scrapper.model.dto.ChatDto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import org.springframework.jdbc.core.RowMapper;

public class ChatDtoRowMapper implements RowMapper<ChatDto> {

    private static final String ID = "id";
    private static final String CREATED_AT = "created_at";

    @Override
    public ChatDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        long id = rs.getLong(ID);
        Timestamp createdAt = rs.getTimestamp(CREATED_AT);
        return new ChatDto(id, createdAt);
    }
}
