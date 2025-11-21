// scrapper/src/main/java/backend/academy/scrapper/config/MetricsConfig.java
package backend.academy.scrapper.config;

import backend.academy.common.model.Resource;
import backend.academy.common.util.UriParser;
import backend.academy.scrapper.service.db.LinkService;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    public MetricsConfig(MeterRegistry registry, LinkService linkService) {
        for (Resource resource : Resource.values()) {
            String typeTag = resource.name().toLowerCase();
            Gauge.builder("active_links", () -> linkService.getLinksWithPagination(0, Integer.MAX_VALUE).stream()
                            .filter(link -> {
                                Resource r = UriParser.determineSupportedResource(link.url());
                                return r == resource;
                            })
                            .count())
                    .description("Number of active links in DB by type")
                    .tag("type", typeTag)
                    .register(registry);
        }
        registry.config().commonTags("application", "scrapper");
    }
}
