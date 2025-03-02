package backend.academy.scrapper.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public final class Link {
    private String link;
    private List<String> tags;
    private List<String> filters;
    private long lastUpdateTimestamp;

}
