package backend.academy.bot.util;

import backend.academy.bot.component.SupportedResource;
import java.net.URISyntaxException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class UriParser {
    public static String parseUri(String stringUri) throws URISyntaxException {
        for (SupportedResource resource : SupportedResource.values()) {
            if (resource.pattern().matcher(stringUri).matches()) {
                return stringUri;
            }
        }
        throw new URISyntaxException(stringUri, "Invalid URI");
    }
}
