package backend.academy.scrapper.service;

import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import backend.academy.scrapper.client.BotApiClient;
import backend.academy.scrapper.client.GitHubApiClient;
import backend.academy.scrapper.client.StackOverflowApiClient;
import backend.academy.scrapper.model.Link;
import backend.academy.scrapper.repository.LinksRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinksService {
    private final LinksRepository linksRepository;
    private final GitHubApiClient gitHubClient;
    private final StackOverflowApiClient stackOverflowClient;
    private final BotApiClient updateClient;

    public void registerChat(long chatId) {
        linksRepository.registerChat(chatId);
    }

    public long deleteChat(long chatId) {
        return linksRepository.removeChat(chatId);
    }

    public ListLinksResponse getLinks(long chatId) {
        Iterable<Link> links = linksRepository.getLinks(chatId);
        Iterator<Link> iterator = links.iterator();

        List<LinkResponse> result = new ArrayList<>();
        while (iterator.hasNext()) {
            Link link = iterator.next();
            result.add(new LinkResponse(chatId, link.link(), link.tags(), link.filters()));
        }
        return new ListLinksResponse(result, result.size());
    }

    public LinkResponse addLink(long chatId, AddLinkRequest addLinkRequest) {
        log.info(addLinkRequest.toString());
        // Instant.now() - заглушка
        linksRepository.addLink(chatId, new Link(addLinkRequest.link(), addLinkRequest.tags(), addLinkRequest.filters(), Instant.now().getEpochSecond()));
        log.info(linksRepository.getLinks(chatId).toString());
        return new LinkResponse(chatId, addLinkRequest.link(), addLinkRequest.tags(), addLinkRequest.filters());
    }


    public LinkResponse removeLink(long chatId, String link) {
        Iterator<Link> iterator = linksRepository.getLinks(chatId).iterator();
        while (iterator.hasNext()) {
            Link link1 = iterator.next();
            if (link1.link().equals(link)) {
                iterator.remove();
                return new LinkResponse(chatId, link1.link(), link1.tags(), link1.filters());
            }
        }
        return null;
    }


    // Запуск задачи каждые 5 минут (300000 мс)
    @Scheduled(fixedRate = 300000)
    public void checkLinks() {

        List<Long> chatIds = List.of();
        for (Long chatId : chatIds) {
            Iterable<Link> links = linksRepository.getLinks(chatId);
            for (Link link : links) {
                // Обработка ссылок
            }
        }
    }
}
