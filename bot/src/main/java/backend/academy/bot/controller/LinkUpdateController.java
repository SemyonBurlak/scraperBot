package backend.academy.bot.controller;

import backend.academy.bot.service.UpdateDispatcher;
import backend.academy.common.model.LinkUpdate;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/update")
@RequiredArgsConstructor
@SuppressFBWarnings(value = "CRLF_INJECTION_LOGS", justification = "id is a Long and cannot contain CRLF characters")
public class LinkUpdateController {

    private final UpdateDispatcher updateDispatcher;

    @PostMapping
    public ResponseEntity<?> sendUpdate(@Validated @RequestBody LinkUpdate update) {
        updateDispatcher.dispatch(update);
        return ResponseEntity.ok().build();
    }
}
