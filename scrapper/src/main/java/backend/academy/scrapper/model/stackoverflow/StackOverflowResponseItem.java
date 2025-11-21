package backend.academy.scrapper.model.stackoverflow;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StackOverflowResponseItem {
    @JsonProperty("title")
    private String title;

    @JsonProperty("owner")
    private Owner owner;

    @JsonProperty("creation_date")
    private long creationDate;

    @JsonProperty("body")
    private String body;

    private Type type;

    public void body(String body) {
        if (body != null && body.length() > 200) {
            this.body = body.substring(0, 200);
        } else {
            this.body = body;
        }
    }

    public enum Type {
        ANSWER,
        COMMENT,
    }
}
