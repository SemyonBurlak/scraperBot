package backend.academy.scrapper.dao.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Getter
@AllArgsConstructor
public class Chat {
    private final long id;
    private final OffsetDateTime createdAt;
}
