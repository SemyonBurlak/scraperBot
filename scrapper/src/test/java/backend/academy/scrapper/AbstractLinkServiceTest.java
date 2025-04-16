package backend.academy.scrapper;

import static org.junit.jupiter.api.Assertions.*;

import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.service.db.LinkService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

public abstract class AbstractLinkServiceTest extends BaseTest {

    protected static final long CHAT_ID = 1337L;
    protected static final String URL = "https://example.com";
    protected static final Instant INITIAL_TIME = Instant.EPOCH;

    protected abstract LinkService linkService();

    protected Link createTestLink() {
        return new Link(URL, List.of(), List.of(), INITIAL_TIME);
    }

    @Test
    void testAddLink() {
        Link link = createTestLink();
        boolean success = linkService().addLink(CHAT_ID, link);
        assertTrue(success, "Ссылка должна успешно добавляться");
    }

    @Test
    void testGetLink() {
        Link link = createTestLink();
        linkService().addLink(CHAT_ID, link);

        List<Link> retrievedLinks = linkService().getLinks(CHAT_ID);
        assertNotNull(retrievedLinks, "Набор ссылок не должен быть null");
        assertEquals(1, retrievedLinks.size(), "Должна быть найдена одна ссылка");
        // Используем get(0), так как в коллекции нет метода getFirst()
        assertEquals(URL, retrievedLinks.get(0).url(), "URL ссылки не совпадает");
    }

    @Test
    void testDeleteLink() {
        Link link = createTestLink();
        linkService().addLink(CHAT_ID, link);

        List<Link> linksBeforeDeletion = linkService().getLinks(CHAT_ID);
        assertEquals(1, linksBeforeDeletion.size(), "Ссылка должна присутствовать до удаления");

        boolean success = linkService().removeLink(CHAT_ID, URL);
        assertTrue(success, "Удаление ссылки должно быть успешным");

        List<Link> linksAfterDeletion = linkService().getLinks(CHAT_ID);
        assertTrue(linksAfterDeletion.isEmpty(), "После удаления список ссылок должен быть пустым");
    }

    @Test
    void testUpdateLink() {
        Link link = createTestLink();
        linkService().addLink(CHAT_ID, link);

        Instant newTimestamp = Instant.ofEpochSecond(322L);
        linkService().updateUpdatedAtByUrl(URL, newTimestamp);

        List<Link> retrievedLinks = linkService().getLinks(CHAT_ID);
        assertNotNull(retrievedLinks, "После обновления список ссылок не должен быть null");
        assertEquals(1, retrievedLinks.size(), "Должна быть найдена одна ссылка");
        assertEquals(
                newTimestamp.getEpochSecond(),
                retrievedLinks.get(0).updatedAt().getEpochSecond(),
                "Время обновления не соответствует ожидаемому значению");
    }
}
