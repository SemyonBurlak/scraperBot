package backend.academy.scrapper.model.dto;

import java.sql.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class SubscriptionDto {
    private final long id;
    private final long chatId;
    private final long linkId;
    private final Timestamp createdAt;
}
