package backend.academy.scrapper;

import backend.academy.scrapper.service.db.LinkService;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest(properties = {"app.access-type=SQL"})
@Getter
public class JdbcLinkServiceTest extends AbstractLinkServiceTest {

    @Autowired
    private LinkService linkService;
}
