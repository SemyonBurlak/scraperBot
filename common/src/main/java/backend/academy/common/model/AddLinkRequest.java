package backend.academy.common.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class AddLinkRequest {
    @JsonProperty("link")
    private String link;
    @JsonProperty("tags")
    private List<String> tags;
    @JsonProperty("filters")
    private List<String> filters;

    @JsonCreator
    public AddLinkRequest() {
    }
}

