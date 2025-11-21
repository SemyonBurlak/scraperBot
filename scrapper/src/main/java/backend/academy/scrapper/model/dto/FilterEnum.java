package backend.academy.scrapper.model.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum FilterEnum {
    NAME("name");

    private final String value;
}
