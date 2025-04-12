package backend.academy.scrapper.client;

import backend.academy.scrapper.model.github.GitHubResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
@Component
public interface GitHubApiClient {

    @GetExchange("/search/issues?q=repo:{owner}/{repo}+is:issue+created:>={isoFromDate}&sort=created&order=desc")
    GitHubResponse getGitHubIssuesResponse(
            @PathVariable("owner") String owner,
            @PathVariable("repo") String repo,
            @PathVariable("isoFromDate") String fromDate);
}
