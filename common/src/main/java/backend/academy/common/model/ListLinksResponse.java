package backend.academy.common.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class ListLinksResponse implements Response {
    @JsonProperty("links")
    private List<LinkResponse> links;

    @JsonProperty("size")
    private Integer size;

    @JsonCreator
    public ListLinksResponse() {}
}
