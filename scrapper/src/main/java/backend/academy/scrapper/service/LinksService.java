//package backend.academy.scrapper.service;
//
//import backend.academy.common.model.AddLinkRequest;
//import backend.academy.common.model.LinkResponse;
//import backend.academy.common.model.LinkUpdate;
//import backend.academy.common.model.ListLinksResponse;
//import backend.academy.common.model.SupportedResource;
//import backend.academy.scrapper.client.BotApiClient;
//import backend.academy.scrapper.client.GitHubApiClient;
//import backend.academy.scrapper.client.GitHubRepo;
//import backend.academy.scrapper.client.StackOverflowApiClient;
//import backend.academy.scrapper.client.StackOverflowResponse;
//import backend.academy.scrapper.model.Link;
//import backend.academy.scrapper.repository.LinksRepository;
//import java.time.Instant;
//import java.util.ArrayList;
//import java.util.Iterator;
//import java.util.List;
//import java.util.Set;
//import java.util.regex.Matcher;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class LinksService {
//    private final LinksRepository linksRepository;
//    private final GitHubApiClient gitHubClient;
//    private final StackOverflowApiClient stackOverflowClient;
//    private final BotApiClient updateClient;
//
//    public void registerChat(long chatId) {
//        linksRepository.registerChat(chatId);
//    }
//
//    public long deleteChat(long chatId) {
//        return linksRepository.removeChat(chatId);
//    }
//
//    public ListLinksResponse getLinks(long chatId) {
//        Iterable<Link> links = linksRepository.getLinks(chatId);
//
//        if (links == null) {
//            return null;
//        }
//
//        Iterator<Link> iterator = links.iterator();
//
//        List<LinkResponse> result = new ArrayList<>();
//        while (iterator.hasNext()) {
//            Link link = iterator.next();
//            result.add(new LinkResponse(chatId, link.url(), link.tags(), link.filters()));
//        }
//        return new ListLinksResponse(result, result.size());
//    }
//
//    // TODO: добавить проверку существования ресурса
//    public LinkResponse addLink(long chatId, AddLinkRequest addLinkRequest) {
//        // Instant.now() - заглушка
//        linksRepository.addLink(
//                chatId,
//                new Link(
//                        addLinkRequest.link(),
//                        addLinkRequest.tags(),
//                        addLinkRequest.filters(),
//                        Instant.now().getEpochSecond()));
//        return new LinkResponse(chatId, addLinkRequest.link(), addLinkRequest.tags(), addLinkRequest.filters());
//    }
//
//    public LinkResponse removeLink(long chatId, String link) {
//        Iterator<Link> iterator = linksRepository.getLinks(chatId).iterator();
//        while (iterator.hasNext()) {
//            Link link1 = iterator.next();
//            if (link1.url().equals(link)) {
//                iterator.remove();
//                return new LinkResponse(chatId, link1.url(), link1.tags(), link1.filters());
//            }
//        }
//        return null;
//    }
//
//    // Простейший планировщик. Запуск задачи каждые 5 минут (300000 мс)
//    @Scheduled(fixedRate = 300000)
//    public void checkLinks() {
//        log.info("Обработка ссылок");
//        Set<Long> chatIds = linksRepository.getChatIds();
//        for (Long chatId : chatIds) {
//            Iterable<Link> links = linksRepository.getLinks(chatId);
//            for (Link link : links) {
//                if (link.url().contains("github.com")) {
//                    log.info("Проверка github ссылки {}", link.url());
//                    Matcher matcher = SupportedResource.GITHUB.pattern().matcher(link.url());
//                    matcher.find();
//                    GitHubRepo gitHubRepo = gitHubClient.getRepository(matcher.group("owner"), matcher.group("repo"));
//                    log.info(
//                            "Последнее обновление {}",
//                            Instant.parse(gitHubRepo.updatedAt()).getEpochSecond());
//                    if (link.lastUpdateTimestamp()
//                            < Instant.parse(gitHubRepo.updatedAt()).getEpochSecond()) {
//                        log.info("Найдено обновление github {}", link.url());
//                        LinkUpdate linkUpdate = new LinkUpdate(0L, link.url(), "update description", List.of(chatId));
//                        updateClient.sendUpdate(linkUpdate);
//                    }
//
//                } else if (link.url().contains("stackoverflow.com")) {
//                    log.info("Проверка stackoverflow ссылки {}", link.url());
//                    Matcher matcher = SupportedResource.STACK_OVERFLOW.pattern().matcher(link.url());
//                    matcher.find();
//                    StackOverflowResponse stackOverflowResponse =
//                            stackOverflowClient.getQuestion(Long.parseLong(matcher.group("id")));
//                    log.info(
//                            "Последнее обновление {}",
//                            stackOverflowResponse.items().getFirst().lastActivityDate());
//                    if (link.lastUpdateTimestamp()
//                            < stackOverflowResponse.items().getFirst().lastActivityDate()) {
//                        log.info("Найдено обновление stackoverflow {}", link.url());
//                        LinkUpdate linkUpdate = new LinkUpdate(0L, link.url(), "update description", List.of(chatId));
//                        updateClient.sendUpdate(linkUpdate);
//                    }
//                }
//            }
//        }
//    }
//}
