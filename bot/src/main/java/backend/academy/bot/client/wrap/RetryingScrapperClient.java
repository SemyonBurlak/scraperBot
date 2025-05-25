package backend.academy.bot.client.wrap;

import backend.academy.bot.client.ScrapperApiClient;
import backend.academy.common.model.AddLinkRequest;
import backend.academy.common.model.LinkResponse;
import backend.academy.common.model.ListLinksResponse;
import backend.academy.common.model.RemoveLinkRequest;
import java.util.Set;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Slf4j
@RequiredArgsConstructor
public class RetryingScrapperClient implements ScrapperApiClient {

    private static final int MAX_ATTEMPTS = 3;
    private static final long BACKOFF_MS = 1_000;

    private static final Set<HttpStatus> RETRYABLE =
        Set.of(HttpStatus.INTERNAL_SERVER_ERROR,
            HttpStatus.BAD_GATEWAY,
            HttpStatus.SERVICE_UNAVAILABLE,
            HttpStatus.GATEWAY_TIMEOUT);

    private final ScrapperApiClient delegate;

    @Override
    public ResponseEntity<Void> registerChat(Long id) {
        return withRetry(() -> delegate.registerChat(id));
    }

    @Override
    public ResponseEntity<Void> deleteChat(Long id) {
        return withRetry(() -> delegate.deleteChat(id));
    }

    @Override
    public ResponseEntity<ListLinksResponse> getLinks(Long chatId) {
        return withRetry(() -> delegate.getLinks(chatId));
    }

    @Override
    public ResponseEntity<LinkResponse> addLink(Long chatId, AddLinkRequest req) {
        return withRetry(() -> delegate.addLink(chatId, req));
    }

    @Override
    public ResponseEntity<LinkResponse> removeLink(Long chatId, RemoveLinkRequest req) {
        return withRetry(() -> delegate.removeLink(chatId, req));
    }

    private static <T> ResponseEntity<T> withRetry(Supplier<ResponseEntity<T>> call) {
        int left = MAX_ATTEMPTS;

        while (true) {
            ResponseEntity<T> rsp = call.get();

            if (!RETRYABLE.contains(rsp.getStatusCode()) || --left == 0)
                return rsp;

            log.warn("Retryable status {} → осталось попыток {}", rsp.getStatusCode(), left);
            try {
                Thread.sleep(BACKOFF_MS);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
