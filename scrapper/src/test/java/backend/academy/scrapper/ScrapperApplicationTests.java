package backend.academy.scrapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.LinkUpdate;
import backend.academy.scrapper.client.BotApiClient;
import backend.academy.scrapper.client.GitHubApiClient;
import backend.academy.scrapper.client.GitHubRepo;
import backend.academy.scrapper.client.StackOverflowApiClient;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.repository.InMemoryLinksRepository;
import backend.academy.scrapper.repository.LinksRepository;
import backend.academy.scrapper.service.LinksService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

public class ScrapperApplicationTests {

    // Тест правильного сохранения ссылок в репозитории.
    @Test
    public void testInMemoryLinksRepositoryAddAndGet() {
        LinksRepository linksRepo = new InMemoryLinksRepository();
        long chatId = 400L;
        linksRepo.registerChat(chatId);
        Link link = new Link(
                "https://github.com/user/repo",
                List.of("java"),
                List.of("filter"),
                Instant.now().getEpochSecond());
        assertTrue(linksRepo.addLink(chatId, link));
        Iterable<Link> links = linksRepo.getLinks(chatId);
        List<Link> linkList = new ArrayList<>();
        links.forEach(linkList::add);
        assertEquals(1, linkList.size());
        assertEquals(link.link(), linkList.getFirst().link());
    }

    // Тест на добавление дубля ссылки.
    @Test
    public void testDuplicateLinkAddition() {
        LinksRepository linksRepo = new InMemoryLinksRepository();
        long chatId = 500L;
        linksRepo.registerChat(chatId);
        Link link = new Link(
                "https://github.com/user/repo",
                List.of("java"),
                List.of("filter"),
                Instant.now().getEpochSecond());
        boolean firstAdd = linksRepo.addLink(chatId, link);
        boolean secondAdd = linksRepo.addLink(chatId, link);
        assertTrue(firstAdd);
        assertTrue(secondAdd);
        Iterable<Link> links = linksRepo.getLinks(chatId);
        List<Link> linkList = new ArrayList<>();
        links.forEach(linkList::add);
        // Ожидаем 2 записи, если дубли не отсекаются.
        assertEquals(2, linkList.size());
    }

    // Тест happy path: добавление и удаление ссылки через LinksService.
    @Test
    public void testAddAndRemoveLinkViaLinksService() {
        InMemoryLinksRepository linksRepo = new InMemoryLinksRepository();
        GitHubApiClient gitHubClient = mock(GitHubApiClient.class);
        StackOverflowApiClient soClient = mock(StackOverflowApiClient.class);
        BotApiClient botApiClient = mock(BotApiClient.class);
        LinksService linksService = new LinksService(linksRepo, gitHubClient, soClient, botApiClient);

        long chatId = 600L;
        linksRepo.registerChat(chatId);
        AddLinkRequest addRequest =
                new AddLinkRequest("https://github.com/user/repo", List.of("java"), List.of("filter"));
        LinkResponse addedResponse = linksService.addLink(chatId, addRequest);
        assertNotNull(addedResponse);
        Iterable<Link> links = linksRepo.getLinks(chatId);
        List<Link> linkList = new ArrayList<>();
        links.forEach(linkList::add);
        assertEquals(1, linkList.size());

        LinkResponse removedResponse = linksService.removeLink(chatId, addRequest.link());
        assertNotNull(removedResponse);
        linkList.clear();
        linksRepo.getLinks(chatId).forEach(linkList::add);
        assertEquals(0, linkList.size());
    }

    // Тест планировщика: обновление отправляется только для тех чатов, где ссылка устарела.
    @Test
    public void testSchedulerSendsUpdateToTrackedUsers() {
        GitHubApiClient gitHubClient = mock(GitHubApiClient.class);
        StackOverflowApiClient soClient = mock(StackOverflowApiClient.class);
        BotApiClient botApiClient = mock(BotApiClient.class);
        InMemoryLinksRepository linksRepo = new InMemoryLinksRepository();
        LinksService linksService = new LinksService(linksRepo, gitHubClient, soClient, botApiClient);

        long chatId = 700L;
        linksRepo.registerChat(chatId);
        long oldTimestamp = Instant.now().getEpochSecond() - 1000;
        Link githubLink = new Link("https://github.com/user/repo", List.of("java"), List.of("filter"), oldTimestamp);
        linksRepo.addLink(chatId, githubLink);

        // Настраиваем gitHubClient: репозиторий обновлён с более новым временем.
        GitHubRepo gitHubRepo = new GitHubRepo();
        String newTime = Instant.now().plusSeconds(2000).toString();
        gitHubRepo.updatedAt(newTime);
        when(gitHubClient.getRepository("user", "repo")).thenReturn(gitHubRepo);

        linksService.checkLinks();

        ArgumentCaptor<LinkUpdate> captor = ArgumentCaptor.forClass(LinkUpdate.class);
        verify(botApiClient, times(1)).sendUpdate(captor.capture());
        LinkUpdate update = captor.getValue();
        assertEquals(githubLink.link(), update.url());
        assertTrue(update.tgChatIds().contains(chatId));
    }
}
