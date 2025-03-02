package backend.academy.bot.model;

import java.util.List;

import backend.academy.bot.component.StateEnum;
import lombok.Getter;
import lombok.Setter;


@Setter
@Getter
public final class State {
    private StateEnum stateEnum;
    private String uri;
    private List<String> tags;
    private List<String> filters;

    public State(StateEnum stateEnum) {
        this.stateEnum = stateEnum;
    }
}
