package backend.academy.scrapper.model;

import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public final class Link {
    private String url;
    private List<String> tags;
    private List<String> filters;
    private Instant updatedAt;
}
