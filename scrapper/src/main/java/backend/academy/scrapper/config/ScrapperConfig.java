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
        @NotEmpty String githubToken,
        @NotEmpty String githubUrl,
        StackOverflowCredentials stackOverflow,
        BotCredentials bot) {
    public record StackOverflowCredentials(@NotEmpty String key, @NotEmpty String accessToken, @NotEmpty String url) {}

    public record BotCredentials(@NotEmpty String url) {}

    @Bean
    public GitHubApiClient gitHubClient(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        RestClient restClient = restClientBuilder
                .baseUrl(githubUrl)
                .messageConverters(converters -> {
                    converters.add(new MappingJackson2HttpMessageConverter(objectMapper));
                })
                .build();
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build();
        return factory.createClient(GitHubApiClient.class);
    }

    @Bean
    public StackOverflowApiClient stackOverflowApiClient(
            RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        RestClient restClient = restClientBuilder
                .baseUrl(stackOverflow.url())
                .messageConverters(converters -> {
                    converters.add(new MappingJackson2HttpMessageConverter(objectMapper));
                })
                .build();
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build();
        return factory.createClient(StackOverflowApiClient.class);
    }

    @Bean
    public BotApiClient botApiClient(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        RestClient restClient = restClientBuilder
                .baseUrl(bot.url())
                .messageConverters(converters -> {
                    converters.add(new MappingJackson2HttpMessageConverter(objectMapper));
                })
                .build();
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build();
        return factory.createClient(BotApiClient.class);
    }
}
