package backend.academy.scrapper.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class SubscriptionFilterDto {
    private final long id;
    private final long subscriptionId;
    private final long filterId;
}
