package backend.academy.scrapper.client;

import backend.academy.scrapper.model.stackoverflow.StackOverflowResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@Component
@HttpExchange
public interface StackOverflowApiClient {

    @GetExchange(
            "/questions/{id}/comments?&fromdate={unixFromDate}&order=desc&sort=creation&site=stackoverflow&filter=!4)LcpX.FV1G6hqTQd")
    StackOverflowResponse getCommentsResponse(
            @PathVariable("id") Long questionId, @PathVariable("unixFromDate") Long creationDate);

    @GetExchange(
            "/questions/{id}/answers?fromdate={unixFromDate}&order=desc&sort=creation&site=stackoverflow&filter=!)qYyqP0KwU_B)Aq)PAZ1")
    StackOverflowResponse getAnswersResponse(
            @PathVariable("id") Long questionId, @PathVariable("unixFromDate") Long creationDate);
}
