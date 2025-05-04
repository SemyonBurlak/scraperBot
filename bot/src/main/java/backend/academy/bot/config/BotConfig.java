package backend.academy.bot.config;

import backend.academy.bot.client.ScrapperApiClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pengrad.telegrambot.TelegramBot;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record BotConfig(
        @NotEmpty String messageTransport, @NotEmpty String telegramToken, @NotEmpty String scrapperUrl, Kafka kafka) {

    public record Kafka(Topics topics) {
        public record Topics(@NotEmpty String linkUpdates, @NotEmpty String dlq) {}
    }

    @Bean
    public TelegramBot telegramBot() {
        return new TelegramBot(telegramToken);
    }

    @Bean
    public ScrapperApiClient scrapperApiClient(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        RestClient restClient = restClientBuilder
                .baseUrl(scrapperUrl) // Используем URL из переменной конфигурации
                .messageConverters(converters -> {
                    converters.add(new MappingJackson2HttpMessageConverter(objectMapper));
                })
                .build();
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build();
        return factory.createClient(ScrapperApiClient.class);
    }
}
