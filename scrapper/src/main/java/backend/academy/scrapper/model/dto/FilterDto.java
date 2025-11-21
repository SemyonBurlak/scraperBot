package backend.academy.scrapper.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class FilterDto {
    private final long id;
    private final FilterEnum key;
    private final String value;
}
