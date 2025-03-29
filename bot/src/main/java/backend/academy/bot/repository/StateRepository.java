package backend.academy.bot.repository;

import backend.academy.bot.model.State;

public interface StateRepository {
    State getState(long chatId);

    State setState(long chatId, State state);

    State removeState(long chatId);
}
