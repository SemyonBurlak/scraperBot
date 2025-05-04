package backend.academy.scrapper.config;

import backend.academy.scrapper.client.BotApiClient;
import backend.academy.scrapper.client.GitHubApiClient;
import backend.academy.scrapper.client.StackOverflowApiClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
@EnableScheduling
public record ScrapperConfig(
        @NotEmpty String accessType,
        @NotEmpty String messageTransport,
        Kafka kafka,
        Scheduler scheduler,
        GitHubCredentials gitHub,
        StackOverflowCredentials stackOverflow,
        BotCredentials bot) {

    public record Kafka(@NotEmpty Topics topics) {
        public record Topics(@NotEmpty String linkUpdates, @NotEmpty String dlq) {}
    }

    public record Scheduler(@NotEmpty String delay, @NotEmpty String pageSize) {}

    public record GitHubCredentials(@NotEmpty String url, @NotEmpty String token) {}

    public record StackOverflowCredentials(
            @NotEmpty String key, @NotEmpty String accessToken, @NotEmpty String url, @NotEmpty String apiVersion) {}

    public record BotCredentials(@NotEmpty String url) {}

    @Bean
    public GitHubApiClient gitHubClient(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        return createClient(restClientBuilder, objectMapper, gitHub.url, GitHubApiClient.class);
    }

    @Bean
    public StackOverflowApiClient stackOverflowApiClient(
            RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        return createClient(
                restClientBuilder,
                objectMapper,
                stackOverflow.url + "/" + stackOverflow.apiVersion,
                StackOverflowApiClient.class);
    }

    @Bean
    public BotApiClient botApiClient(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        return createClient(restClientBuilder, objectMapper, bot.url, BotApiClient.class);
    }

    private <T> T createClient(
            RestClient.Builder builder, ObjectMapper objectMapper, String baseUrl, Class<T> clientClass) {
        RestClient restClient = builder.baseUrl(baseUrl)
                .messageConverters(converters -> converters.add(new MappingJackson2HttpMessageConverter(objectMapper)))
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(clientClass);
    }
}
