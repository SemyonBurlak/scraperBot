package backend.academy.bot.service;

import backend.academy.bot.model.State;
import backend.academy.bot.repository.InMemoryStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class StatesService {

    private final InMemoryStateRepository stateRepository;

    public State getState(long chatId) {
        return stateRepository.getState(chatId);
    }

    public State setState(long chatId, State state) {
        return stateRepository.setState(chatId, state);
    }

    public State removeState(long chatId) {
        return stateRepository.removeState(chatId);
    }
}
