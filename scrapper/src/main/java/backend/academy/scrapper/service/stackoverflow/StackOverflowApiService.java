package backend.academy.scrapper.service.stackoverflow;

import backend.academy.common.model.Resource;
import backend.academy.scrapper.client.StackOverflowApiClient;
import backend.academy.scrapper.model.stackoverflow.StackOverflowResponse;
import backend.academy.scrapper.model.stackoverflow.StackOverflowResponseItem;
import java.time.Instant;
import java.util.List;
import java.util.regex.Matcher;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class StackOverflowApiService {

    private final StackOverflowApiClient stackOverflowApiClient;

    public boolean isExists(String url) {
        long questionId = parseQuestionId(url);
        try {
            stackOverflowApiClient.getAnswersResponse(questionId, 0L);
        } catch (WebClientResponseException.NotFound e) {
            return false;
        }
        return true;
    }

    public Instant getLastCreationInstant(String url) {
        long questionId = parseQuestionId(url);
        try {
            StackOverflowResponse answersResponse = stackOverflowApiClient.getAnswersResponse(questionId, 0L);
            StackOverflowResponse commentsResponse = stackOverflowApiClient.getCommentsResponse(questionId, 0L);

            long lastAnswerEpochSecond;
            long lastCommentEpochSecond;

            if (answersResponse.items().isEmpty()) {
                lastAnswerEpochSecond = 0L;
            } else {
                lastAnswerEpochSecond = answersResponse.items().getFirst().creationDate();
            }

            if (commentsResponse.items().isEmpty()) {
                lastCommentEpochSecond = 0L;
            } else {
                lastCommentEpochSecond = commentsResponse.items().getFirst().creationDate();
            }

            return Instant.ofEpochSecond(Math.max(lastAnswerEpochSecond, lastCommentEpochSecond));
        } catch (WebClientResponseException e) {
            throw e;
        }
    }

    public List<StackOverflowResponseItem> getUpdates(String url, Instant fromDate) {
        long questionId = parseQuestionId(url);
        long lastUpdate = fromDate.plusSeconds(0).getEpochSecond();
        try {
            StackOverflowResponse answerResponse = stackOverflowApiClient.getAnswersResponse(questionId, lastUpdate);
            StackOverflowResponse commentsResponse = stackOverflowApiClient.getCommentsResponse(questionId, lastUpdate);

            log.info(answerResponse.items() + " " + commentsResponse.items());

            log.info(String.valueOf(answerResponse.items().size()));
            return Stream.concat(answerResponse.items().stream(), commentsResponse.items().stream())
                    .collect(Collectors.toList());
        } catch (WebClientResponseException e) {
            throw e;
        }
    }

    private long parseQuestionId(String url) {
        Matcher matcher = Resource.STACK_OVERFLOW.pattern().matcher(url);
        if (matcher.find()) {
            return Long.parseLong(matcher.group("id"));
        }
        throw new IllegalArgumentException("Неверный формат ссылки");
    }
}
