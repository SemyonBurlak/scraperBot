package backend.academy.bot.util;

import backend.academy.bot.component.SupportedResource;
import lombok.extern.slf4j.Slf4j;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
