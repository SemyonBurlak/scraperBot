package backend.academy.bot.config;

import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** RestClient.Builder с таймаутами, основанный исключительно на java.net.http.HttpClient. */
@Configuration
@EnableConfigurationProperties(HttpTimeoutProps.class)
@RequiredArgsConstructor
public class HttpClientConfig {

    private final HttpTimeoutProps props;

    @Bean
    public RestClient.Builder restClientBuilder() {

        // создаём JDK HttpClient с connect-timeout
        java.net.http.HttpClient jdkClient = java.net.http.HttpClient.newBuilder()
                .connectTimeout(Duration.parse(props.connectTimeout()))
                .build();

        // оборачиваем его в Spring-фабрику и задаём read-timeout
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(jdkClient);
        factory.setReadTimeout(Duration.parse(props.readTimeout()));

        return RestClient.builder().requestFactory(factory);
    }
}
