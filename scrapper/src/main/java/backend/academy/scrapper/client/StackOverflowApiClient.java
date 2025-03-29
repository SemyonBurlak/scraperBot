package backend.academy.scrapper.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface StackOverflowApiClient {
    // GET запрос к API StackExchange для получения вопроса по id
    @GetExchange("/2.3/questions/{id}?order=desc&sort=activity&site=stackoverflow")
    StackOverflowResponse getQuestion(@PathVariable("id") Long questionId);
}
