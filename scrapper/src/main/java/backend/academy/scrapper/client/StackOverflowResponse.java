package backend.academy.scrapper.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StackOverflowResponse {
    @JsonProperty("items")
    private List<StackOverflowQuestion> items;
}

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
class StackOverflowQuestion {
    @JsonProperty("last_activity_date")
    private Long lastActivityDate;
}
