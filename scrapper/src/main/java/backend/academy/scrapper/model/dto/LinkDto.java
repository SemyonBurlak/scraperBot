package backend.academy.scrapper.model.dto;

import java.sql.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class LinkDto {
    private final long id;
    private String url;
    private Timestamp updatedAt;
    private Timestamp createdAt;
}
