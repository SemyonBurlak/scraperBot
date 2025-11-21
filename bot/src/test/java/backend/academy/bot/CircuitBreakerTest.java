package backend.academy.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import backend.academy.bot.client.ScrapperApiClient;
import backend.academy.bot.client.wrap.CbScrapperClient;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

class CircuitBreakerTest {

    @RegisterExtension
    static WireMockExtension wm = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private ScrapperApiClient client() {
        RestClient rest = RestClient.builder()
                .baseUrl(wm.getRuntimeInfo().getHttpBaseUrl())
                .requestFactory(new JdkClientHttpRequestFactory())
                .build();

        ScrapperApiClient raw = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(rest))
                .build()
                .createClient(ScrapperApiClient.class);

        return new CbScrapperClient(raw); // breaker: open-time = 1 с
    }

    @Test
    void breakerTripsBeforeReadTimeout() {
        wm.stubFor(get("/links")
                .inScenario("cb")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("open"));

        wm.stubFor(get("/links")
                .inScenario("cb")
                .whenScenarioStateIs("open")
                .willReturn(aResponse()
                        .withFixedDelay(5_000) // 5 секунд
                        .withStatus(200)));

        ScrapperApiClient api = client();

        /* ---------- запускаем 1-й запрос — имитируем сбой ---------- */
        try {
            api.getLinks(1L); // ждём обычным образом
        } catch (Exception ignored) {
        }

        long start = System.nanoTime();
        assertThatThrownBy(() -> api.getLinks(1L)).isInstanceOf(RuntimeException.class); // CB бросает до HTTP
        long ms = Duration.ofNanos(System.nanoTime() - start).toMillis();

        assert ms < 1500 : "Circuit Breaker не сработал, прошло " + ms + " мс";
    }
}
