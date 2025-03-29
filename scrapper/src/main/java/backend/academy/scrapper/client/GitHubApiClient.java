package backend.academy.scrapper.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface GitHubApiClient {
    // GET https://api.github.com/repos/{owner}/{repo}
    @GetExchange("/repos/{owner}/{repo}")
    GitHubRepo getRepository(@PathVariable("owner") String owner, @PathVariable("repo") String repo);
}
