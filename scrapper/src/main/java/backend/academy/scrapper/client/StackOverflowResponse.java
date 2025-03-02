package backend.academy.scrapper.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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
