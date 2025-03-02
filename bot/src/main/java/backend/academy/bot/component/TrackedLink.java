package backend.academy.bot.component;

import java.net.URI;
import java.util.Map;
import java.util.Set;

public record TrackedLink(URI uri, Set<String> tags, Map<String, String> filters) {
    @Override
    public String toString() {
        return uri.toString();
    }
}

