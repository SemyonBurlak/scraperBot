package backend.academy.scrapper.dao.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class SubscriptionTagsDto {
    private final long id;
    private final long subscriptionId;
    private final long tagId;
}
