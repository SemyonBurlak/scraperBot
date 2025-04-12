package backend.academy.scrapper.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class TagDto {
    private final long id;
    private final String name;
}
