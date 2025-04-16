package backend.academy.scrapper;

import backend.academy.common.model.LinkUpdate;
import backend.academy.scrapper.client.BotApiClient;
import backend.academy.scrapper.model.Chat;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.model.github.GitHubIssue;
import backend.academy.scrapper.model.github.GitHubUser;
import backend.academy.scrapper.model.stackoverflow.Owner;
import backend.academy.scrapper.model.stackoverflow.StackOverflowResponseItem;
import backend.academy.scrapper.model.stackoverflow.StackOverflowResponseItem.Type;
import backend.academy.scrapper.scheduler.Scheduler;
import backend.academy.scrapper.service.db.ChatService;
import backend.academy.scrapper.service.db.LinkService;
import backend.academy.scrapper.service.github.GitHubApiService;
import backend.academy.scrapper.service.stackoverflow.StackOverflowApiService;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchedulerTest {

    @Mock
    private ChatService chatService;
    @Mock
    private LinkService linkService;
    @Mock
    private BotApiClient botApiClient;
    @Mock
    private GitHubApiService gitHubApiService;
    @Mock
    private StackOverflowApiService stackOverflowApiService;

    @InjectMocks
    private Scheduler scheduler;

    @Captor
    private ArgumentCaptor<LinkUpdate> linkUpdateCaptor;

    @BeforeEach
    void setUp() {
        scheduler.pageSize(2);
    }

    @Test
    void testScheduleWithGitHubUpdates() {
        // Устанавливаем дату в объекте Link "старой", чтобы внешнее обновление (новее) сработало.
        Link link1 = new Link(
            "https://github.com/owner1/repo1",
            Collections.emptyList(),
            Collections.emptyList(),
            Instant.parse("2025-04-15T00:00:00Z") // старая дата (БД)
        );
        Link link2 = new Link(
            "https://github.com/owner2/repo2",
            Collections.emptyList(),
            Collections.emptyList(),
            Instant.parse("2025-04-15T10:00:00Z")
        );

        when(linkService.getLinksWithPagination(0, 2)).thenReturn(List.of(link1, link2));
        when(linkService.getLinksWithPagination(1, 2)).thenReturn(List.of());

        when(chatService.getChats(link1.url()))
            .thenReturn(List.of(new Chat(10L), new Chat(20L)));
        when(chatService.getChats(link2.url()))
            .thenReturn(List.of(new Chat(30L)));

        // Для link1 внешняя дата обновления новее (10:00Z > 00:00Z)
        when(gitHubApiService.getLastUpdateInstant(link1.url()))
            .thenReturn(Instant.parse("2025-04-15T10:00:00Z"));
        // Для link2 обновлений нет (даты совпадают)
        when(gitHubApiService.getLastUpdateInstant(link2.url()))
            .thenReturn(Instant.parse("2025-04-15T10:00:00Z"));

        GitHubIssue issue = new GitHubIssue(
            "Issue title",
            "2025-04-15T10:00:00Z",
            new GitHubUser("testUser"),
            "Issue body"
        );
        when(gitHubApiService.getUpdates(eq(link1.url()), any(Instant.class)))
            .thenReturn(List.of(issue));
        when(gitHubApiService.getUpdates(eq(link2.url()), any(Instant.class)))
            .thenReturn(List.of());

        scheduler.schedule();

        // Ожидаем, что для link1 вызов update произойдёт с новым временем
        verify(linkService).updateUpdatedAtByUrl(
            eq(link1.url()),
            eq(Instant.parse("2025-04-15T10:00:00Z"))
        );
        verify(linkService, never()).updateUpdatedAtByUrl(eq(link2.url()), any());

        verify(botApiClient, times(1)).sendUpdate(linkUpdateCaptor.capture());
        LinkUpdate capturedUpdate = linkUpdateCaptor.getValue();

        assertThat(capturedUpdate.url()).isEqualTo(link1.url());
        assertThat(capturedUpdate.description())
            .contains(issue.title(), issue.body(), issue.user().login());
        assertThat(capturedUpdate.tgChatIds()).containsExactlyInAnyOrder(10L, 20L);
    }

    @Test
    void testScheduleWithStackOverflowUpdates() {
        // Устанавливаем дату в объекте Link "старой" — 00:00, чтобы внешнее обновление (10:00) сработало.
        Link link = new Link(
            "https://stackoverflow.com/questions/12345/test-quest",
            Collections.emptyList(),
            Collections.emptyList(),
            Instant.parse("2025-04-15T00:00:00Z")
        );

        when(linkService.getLinksWithPagination(0, 2)).thenReturn(List.of(link));
        when(linkService.getLinksWithPagination(1, 2)).thenReturn(List.of());

        when(chatService.getChats(link.url()))
            .thenReturn(List.of(new Chat(101L), new Chat(102L)));

        // Здесь внешнее обновление новее (10:00 > 00:00)
        when(stackOverflowApiService.getLastCreationInstant(link.url()))
            .thenReturn(Instant.parse("2025-04-15T10:00:00Z"));

        // Новый timestamp для 2025-04-15T10:00:00Z
        long newTimestamp = Instant.parse("2025-04-15T10:00:00Z").getEpochSecond(); // Например, 1744711200L
        StackOverflowResponseItem answer = new StackOverflowResponseItem(
            "New answer title",
            new Owner("answerUser"),
            newTimestamp,
            "Body of answer",
            Type.ANSWER
        );
        StackOverflowResponseItem comment = new StackOverflowResponseItem(
            "Comment on something",
            new Owner("commentUser"),
            newTimestamp,
            "Comment body",
            Type.COMMENT
        );

        when(stackOverflowApiService.getUpdates(eq(link.url()), any(Instant.class)))
            .thenReturn(List.of(answer, comment));

        scheduler.schedule();

        // Ожидаем, что обновление даты произойдёт с новым временем "2025-04-15T10:00:00Z"
        verify(linkService).updateUpdatedAtByUrl(
            eq(link.url()),
            eq(Instant.parse("2025-04-15T10:00:00Z"))
        );

        verify(botApiClient, times(2)).sendUpdate(linkUpdateCaptor.capture());
        List<LinkUpdate> allUpdates = linkUpdateCaptor.getAllValues();
        assertThat(allUpdates).hasSize(2);

        LinkUpdate first = allUpdates.get(0);
        LinkUpdate second = allUpdates.get(1);

        assertThat(first.url()).isEqualTo(link.url());
        assertThat(second.url()).isEqualTo(link.url());
        assertThat(first.description()).contains("New answer title", "Body of answer", "answerUser");
        assertThat(second.description()).contains("Comment on something", "Comment body", "commentUser");
        assertThat(first.tgChatIds()).containsExactlyInAnyOrder(101L, 102L);
        assertThat(second.tgChatIds()).containsExactlyInAnyOrder(101L, 102L);
    }

    @Test
    void testScheduleWithNoUpdates() {
        Link link = new Link(
            "https://github.com/owner/repo",
            Collections.emptyList(),
            Collections.emptyList(),
            Instant.parse("2025-04-15T10:00:00Z")
        );

        when(linkService.getLinksWithPagination(0, 2)).thenReturn(List.of(link));
        when(linkService.getLinksWithPagination(1, 2)).thenReturn(List.of());

        when(gitHubApiService.getLastUpdateInstant(link.url()))
            .thenReturn(Instant.parse("2025-04-15T10:00:00Z"));
        when(gitHubApiService.getUpdates(eq(link.url()), any(Instant.class)))
            .thenReturn(Collections.emptyList());

        scheduler.schedule();

        verify(linkService, never()).updateUpdatedAtByUrl(any(), any());
        verify(botApiClient, never()).sendUpdate(any());
    }

    @Test
    void testScheduleWithInvalidResource() {
        Link invalidLink = new Link(
            "https://exmaple.com",
            Collections.emptyList(),
            Collections.emptyList(),
            Instant.now()
        );

        when(linkService.getLinksWithPagination(0, 2)).thenReturn(List.of(invalidLink));

        scheduler.schedule();

        verify(linkService, never()).updateUpdatedAtByUrl(any(), any());
        verify(botApiClient, never()).sendUpdate(any());
    }
}
