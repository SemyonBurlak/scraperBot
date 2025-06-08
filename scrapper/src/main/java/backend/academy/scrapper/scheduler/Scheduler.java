package backend.academy.scrapper.scheduler;

import backend.academy.common.model.LinkUpdate;
import backend.academy.common.model.Resource;
import backend.academy.common.util.UriParser;
import backend.academy.scrapper.exception.InvalidParameterException;
import backend.academy.scrapper.model.Chat;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.model.github.GitHubIssue;
import backend.academy.scrapper.model.stackoverflow.StackOverflowResponseItem;
import backend.academy.scrapper.service.db.ChatService;
import backend.academy.scrapper.service.db.LinkService;
import backend.academy.scrapper.service.github.GitHubApiService;
import backend.academy.scrapper.service.stackoverflow.StackOverflowApiService;
import backend.academy.scrapper.service.transport.MessageTransport;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@Slf4j
public class Scheduler {

    @Value("${app.scheduler.page-size}")
    @Setter
    private int pageSize;

    private final ChatService chatService;
    private final LinkService linkService;
    private final MessageTransport messageTransport;
    private final GitHubApiService gitHubApiService;
    private final StackOverflowApiService stackOverflowApiService;
    private final MeterRegistry registry;

    @Scheduled(fixedDelayString = "${app.scheduler.delay}")
    public void schedule() {
        int pageNum = 0;
        List<Link> linksPage;

        log.info("Запуск планировщика для обработки ссылок");

        try {
            do {
                log.debug("Получаем ссылки для страницы: {}", pageNum);
                linksPage = linkService.getLinksWithPagination(pageNum, pageSize);

                if (linksPage.isEmpty()) {
                    log.info("Страница {} пуста, завершение обработки", pageNum);
                }

                for (Link link : linksPage) {
                    log.info("Обрабатываем ссылку: {}", link.url());
                    processLink(link);
                }

                pageNum++;
            } while (!linksPage.isEmpty());

            log.info("Обработка ссылок завершена, обработано страниц: {}", pageNum);
        } catch (Exception e) {
            log.error("Ошибка в работе планировщика", e);
        }
    }

    private void processLink(Link link) {
        Resource resource = UriParser.determineSupportedResource(link.url());
        if (resource == null) {
            throw new InvalidParameterException("Invalid resource");
        }

        Timer.Sample sample = Timer.start(registry);

        Instant updatedAt;
        List<LinkUpdate> linkUpdates =
                switch (resource) {
                    case GITHUB -> {
                        log.info("Проверка GitHub ресурса: {}", link.url());
                        updatedAt = gitHubApiService.getLastUpdateInstant(link.url());
                        yield getGitHubLinkUpdates(link);
                    }
                    case STACK_OVERFLOW -> {
                        log.info("Обработка StackOverflow ресурса: {}", link.url());
                        updatedAt = stackOverflowApiService.getLastCreationInstant(link.url());
                        yield getStackOverflowLinkUpdates(link);
                    }
                    default -> throw new InvalidParameterException("Invalid resource: " + resource);
                };

        // останавливаем таймер и записываем перцентильные метрики
        sample.stop(Timer.builder("scrape_duration_seconds")
                .description("Duration of one scrape operation")
                .publishPercentiles(0.5, 0.95, 0.99)
                .tag("type", resource.name().toLowerCase())
                .register(registry));

        log.info("Время последнего обновления: {} (в БД: {})", updatedAt, link.updatedAt());

        if (updatedAt.isAfter(link.updatedAt())) {
            if (!linkService.updateUpdatedAtByUrl(link.url(), updatedAt)) {
                log.warn("Не удалось обновить время: {}", link.url());
            }
            log.info("Обновлена ссылка: {}", link.url());
            for (LinkUpdate linkUpdate : linkUpdates) {
                messageTransport.sendLinkUpdate(linkUpdate);
            }
        }
    }

    private List<LinkUpdate> getGitHubLinkUpdates(Link link) {
        List<GitHubIssue> gitHubIssues = gitHubApiService.getUpdates(link.url(), link.updatedAt());
        List<Long> chatIds =
                chatService.getChats(link.url()).stream().map(Chat::id).collect(Collectors.toList());

        return gitHubIssues.stream()
                .map(issue -> new LinkUpdate(
                        0L,
                        link.url(),
                        issue.title() + " " + issue.body() + " " + issue.user().login(),
                        chatIds))
                .collect(Collectors.toList());
    }

    private List<LinkUpdate> getStackOverflowLinkUpdates(Link link) {
        List<StackOverflowResponseItem> items = stackOverflowApiService.getUpdates(link.url(), link.updatedAt());
        List<Long> chatIds =
                chatService.getChats(link.url()).stream().map(Chat::id).collect(Collectors.toList());

        return items.stream()
                .map(item -> new LinkUpdate(
                        0L,
                        link.url(),
                        item.title() + " " + item.body() + " " + item.owner().displayName(),
                        chatIds))
                .collect(Collectors.toList());
    }
}
