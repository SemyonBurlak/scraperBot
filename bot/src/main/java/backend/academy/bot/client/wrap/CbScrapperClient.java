package backend.academy.bot.client.wrap;

import backend.academy.bot.client.ScrapperApiClient;
import backend.academy.common.model.*;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

@RequiredArgsConstructor
public class CbScrapperClient implements ScrapperApiClient {

    private static final Duration OPEN_TIME = Duration.ofSeconds(1);

    private final ScrapperApiClient delegate;
    private final AtomicReference<Instant> openUntil = new AtomicReference<>(Instant.EPOCH);

    @Override
    public ResponseEntity<Void> registerChat(Long id) {
        return call(() -> delegate.registerChat(id));
    }

    @Override
    public ResponseEntity<Void> deleteChat(Long id) {
        return call(() -> delegate.deleteChat(id));
    }

    @Override
    public ResponseEntity<ListLinksResponse> getLinks(Long chatId) {
        return call(() -> delegate.getLinks(chatId));
    }

    @Override
    public ResponseEntity<LinkResponse> addLink(Long chatId, AddLinkRequest r) {
        return call(() -> delegate.addLink(chatId, r));
    }

    @Override
    public ResponseEntity<LinkResponse> removeLink(Long chatId, RemoveLinkRequest r) {
        return call(() -> delegate.removeLink(chatId, r));
    }

    private <T> ResponseEntity<T> call(Supplier<ResponseEntity<T>> sup) {
        if (Instant.now().isBefore(openUntil.get())) throw new IllegalStateException("Circuit breaker is OPEN");

        try {
            return sup.get();
        } catch (RuntimeException ex) {
            openUntil.set(Instant.now().plus(OPEN_TIME));
            throw ex;
        }
    }
}
