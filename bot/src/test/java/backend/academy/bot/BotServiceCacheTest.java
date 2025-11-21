package backend.academy.bot;

import backend.academy.bot.client.ScrapperApiClient;
import backend.academy.bot.service.BotService;
import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import backend.academy.common.model.RemoveLinkRequest;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.TestConstructor.AutowireMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@Testcontainers
@TestConstructor(autowireMode = AutowireMode.ALL)
class BotServiceCacheTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:6.2-alpine")
        .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProps(DynamicPropertyRegistry reg) {
        reg.add("spring.data.redis.host",  redis::getHost);          // было spring.redis.host
        reg.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        reg.add("spring.cache.redis.time-to-live", () -> "10m");
    }

    @Autowired
    private BotService botService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private ScrapperApiClient scrapperApiClient;

    private final long CHAT_ID = 42L;
    private ListLinksResponse dummyResponse;

    @BeforeEach
    void setUp() {
        cacheManager.getCache("links").clear();

        dummyResponse = new ListLinksResponse()
            .links(Collections.emptyList())
            .size(0);
        when(scrapperApiClient.getLinks(eq(CHAT_ID)))
            .thenReturn(ResponseEntity.ok(dummyResponse));

        LinkResponse addResp = new LinkResponse()
            .id(1L)
            .url("https://example.com")
            .tags(Collections.emptyList())
            .filters(Collections.emptyList());
        when(scrapperApiClient.addLink(eq(CHAT_ID), any(AddLinkRequest.class)))
            .thenReturn(ResponseEntity.ok(addResp));

        LinkResponse removeResp = new LinkResponse()
            .id(2L)
            .url("https://example.com")
            .tags(Collections.emptyList())
            .filters(Collections.emptyList());
        when(scrapperApiClient.removeLink(eq(CHAT_ID), any(RemoveLinkRequest.class)))
            .thenReturn(ResponseEntity.ok(removeResp));
    }

    @Test
    void testGetLinksIsCached() {
        ListLinksResponse first  = botService.getLinks(CHAT_ID);
        ListLinksResponse second = botService.getLinks(CHAT_ID);

        assertEquals(first, second, "Оба ответа должны быть одним и тем же объектом из кэша");
        verify(scrapperApiClient, times(1)).getLinks(CHAT_ID);
    }

    @Test
    void testCacheEvictedOnAddLink() {
        botService.getLinks(CHAT_ID);
        verify(scrapperApiClient, times(1)).getLinks(CHAT_ID);

        botService.addLink(CHAT_ID, new AddLinkRequest()
            .link("https://example.com")
            .tags(Collections.emptyList())
            .filters(Collections.emptyList()));
        botService.getLinks(CHAT_ID);
        verify(scrapperApiClient, times(2)).getLinks(CHAT_ID);
    }

    @Test
    void testCacheEvictedOnRemoveLink() {
        botService.getLinks(CHAT_ID);
        verify(scrapperApiClient, times(1)).getLinks(CHAT_ID);

        botService.removeLink(CHAT_ID, new RemoveLinkRequest()
            .link("https://example.com"));
        botService.getLinks(CHAT_ID);
        verify(scrapperApiClient, times(2)).getLinks(CHAT_ID);
    }
}
