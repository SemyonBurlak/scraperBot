package backend.academy.scrapper.service.github;

import backend.academy.common.model.Resource;
import backend.academy.scrapper.client.GitHubApiClient;
import backend.academy.scrapper.exception.InvalidParameterException;
import backend.academy.scrapper.model.github.GitHubIssue;
import backend.academy.scrapper.model.github.GitHubResponse;
import java.time.Instant;
import java.util.List;
import java.util.regex.Matcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@RequiredArgsConstructor
@Slf4j
@Component
public class GitHubApiService {

    private final GitHubApiClient gitHubApiClient;

    public Instant getLastUpdateInstant(String url) {
        try {
            Repo repo = parseRepo(url);
            GitHubResponse response =
                    gitHubApiClient.getGitHubIssuesResponse(repo.owner, repo.repo, Instant.EPOCH.toString());
            if (response.totalCount() == 0) {
                return Instant.EPOCH;
            }
            return Instant.parse(response.issues().getFirst().createdAt());
        } catch (WebClientResponseException e) {
            throw e;
        }
    }

    public List<GitHubIssue> getUpdates(String url, Instant lastUpdate) {
        try {
            Repo repo = parseRepo(url);
            GitHubResponse response = gitHubApiClient.getGitHubIssuesResponse(
                    repo.owner, repo.repo, lastUpdate.plusSeconds(1L).toString());
            if (response.totalCount() == 0) {
                return List.of();
            }
            return response.issues();
        } catch (WebClientResponseException e) {
            throw e;
        }
    }

    private Repo parseRepo(String url) {
        Matcher matcher = Resource.GITHUB.pattern().matcher(url);
        if (matcher.find()) {
            return new Repo(matcher.group("owner"), matcher.group("repo"));
        }
        throw new InvalidParameterException("Invalid URL: " + url);
    }

    record Repo(String owner, String repo) {}
}
