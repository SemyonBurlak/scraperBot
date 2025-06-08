package backend.academy.scrapper;

import backend.academy.scrapper.scheduler.Scheduler;
import backend.academy.scrapper.service.db.LinkService;
import backend.academy.scrapper.service.github.GitHubApiService;
import backend.academy.scrapper.service.stackoverflow.StackOverflowApiService;
import backend.academy.scrapper.service.transport.MessageTransport;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SchedulerMetricsTest {

    @Test
    void scrapeDurationTimerExists() {
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        LinkService linkService = mock(LinkService.class);
        GitHubApiService gh = mock(GitHubApiService.class);
        StackOverflowApiService so = mock(StackOverflowApiService.class);
        MessageTransport mt = mock(MessageTransport.class);

        when(linkService.getLinksWithPagination(anyInt(), anyInt())).thenReturn(List.of());

        Scheduler scheduler = new Scheduler(
            mock(),
            linkService,
            mt,
            gh,
            so,
            registry
        );

        scheduler.schedule();

        registry.get("scrape_duration_seconds")
            .tags("type", "github")
            .timer();
        registry.get("scrape_duration_seconds")
            .tags("type", "stackoverflow")
            .timer();
    }
}
