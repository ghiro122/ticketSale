package com.demo.ticketSale.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app")
@Getter
@RequiredArgsConstructor
public class AppProperties {

    @Positive
    private final int seatLockMinutes;

    @Positive
    private final long lockCleanupIntervalMs;

    // HS256 richiede almeno 32 byte
    @NotBlank
    @Size(min = 32)
    private final String jwtSecret;

    @Positive
    private final int jwtExpirationMinutes;

    @NotEmpty
    private final List<String> corsAllowedOrigins;
}
