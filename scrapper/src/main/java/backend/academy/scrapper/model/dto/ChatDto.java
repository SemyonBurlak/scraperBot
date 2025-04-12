package backend.academy.scrapper.model.dto;

import java.sql.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ChatDto {
    private final long id;
    private final Timestamp createdAt;
}
