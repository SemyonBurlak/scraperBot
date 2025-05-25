package backend.academy.bot.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "http")
public record HttpTimeoutProps(
    @NotBlank String connectTimeout,
    @NotBlank String readTimeout) {}
