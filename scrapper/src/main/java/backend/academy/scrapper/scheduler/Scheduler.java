package backend.academy.scrapper.scheduler;

import backend.academy.common.model.LinkUpdate;
import backend.academy.common.model.Resource;
import backend.academy.common.util.UriParser;
import backend.academy.scrapper.client.BotApiClient;
import backend.academy.scrapper.exception.InvalidParameterException;
import backend.academy.scrapper.model.Chat;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.model.github.GitHubIssue;
import backend.academy.scrapper.model.stackoverflow.StackOverflowResponseItem;
import backend.academy.scrapper.service.db.ChatService;
import backend.academy.scrapper.service.db.LinkService;
import backend.academy.scrapper.service.github.GitHubApiService;
import backend.academy.scrapper.service.stackoverflow.StackOverflowApiService;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@RequiredArgsConstructor
@Component
@Slf4j
public class Scheduler {

    @Value("${app.scheduler.page-size}")
    private int pageSize;

    private final ChatService chatService;
    private final LinkService linkService;

    private final BotApiClient botApiClient;
    private final GitHubApiService gitHubApiService;
    private final StackOverflowApiService stackOverflowApiService;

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

        // Получаем время последнего обновления и набор обновлений в зависимости от типа ресурса
        Instant updatedAt;
        List<LinkUpdate> linkUpdates = switch (resource) {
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

        log.info(linkUpdates.toString());

        log.info("Время последнего обновления: {} (в БД: {})", updatedAt, link.updatedAt());
        // Если имеются обновления, отправляем их
        if (updatedAt.isAfter(link.updatedAt())) {

            if (!linkService.updateUpdatedAtByUrl(link.url(), updatedAt)) {
                log.warn("Не удалось обновить время: {}", link.url());
            }

            log.info("Обновлена ссылка: {}", link.url());
            // TODO: Отправлять обновления пакетом
            for (LinkUpdate linkUpdate : linkUpdates) {
                botApiClient.sendUpdate(linkUpdate);
            }
        }
    }

    private List<LinkUpdate> getGitHubLinkUpdates(Link link) {
        List<GitHubIssue> gitHubIssues = gitHubApiService.getUpdates(link.url(), link.updatedAt());
        // Получаем идентификаторы чатов, связанных с данным URL
        List<Long> chatIds = chatService.getChats(link.url()).stream()
            .map(Chat::id)
            .collect(Collectors.toList());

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
        // Получаем идентификаторы чатов, связанных с данным URL
        List<Long> chatIds = chatService.getChats(link.url()).stream()
            .map(Chat::id)
            .collect(Collectors.toList());

        return items.stream()
            .map(item -> new LinkUpdate(
                0L,
                link.url(),
                item.title() + " " + item.body() + " " + item.owner().displayName(),
                chatIds))
            .collect(Collectors.toList());
    }

}
