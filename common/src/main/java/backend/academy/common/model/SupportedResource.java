package backend.academy.common.model;

import java.util.regex.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum SupportedResource {
    GITHUB(Pattern.compile("(https://)?(www\\.)?github\\.com/(?<owner>[^/]+)/(?<repo>[^/]+)")),
    STACK_OVERFLOW(Pattern.compile("(https://)?(www\\.)?stackoverflow\\.com/questions/(?<id>\\d+)/[^/]+"));

    private final Pattern pattern;
}
