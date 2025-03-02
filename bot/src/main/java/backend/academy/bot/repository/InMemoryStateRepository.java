package backend.academy.bot.repository;

import backend.academy.bot.model.State;
import lombok.Getter;
import org.springframework.stereotype.Repository;
import java.util.HashMap;
import java.util.Map;

@Repository
@Getter
public class InMemoryStateRepository implements StateRepository {
    private final Map<Long, State> trackedLinks = new HashMap<>();

    @Override
    public State getState(long chatId) {
        return trackedLinks.get(chatId);
    }

    @Override
    public State setState(long chatId, State state) {
        return trackedLinks.put(chatId, state);
    }

    @Override
    public State removeState(long chatId) {
        return trackedLinks.remove(chatId);
    }
}
