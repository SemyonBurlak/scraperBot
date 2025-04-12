package backend.academy.common.util;

import backend.academy.common.model.Resource;

public class UriParser {
    public static Resource determineSupportedResource(String stringUri) {
        for (Resource resource : Resource.values()) {
            if (resource.pattern().matcher(stringUri).matches()) {
                return resource;
            }
        }
        return null;
    }
}
