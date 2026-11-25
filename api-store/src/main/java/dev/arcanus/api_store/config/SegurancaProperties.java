package dev.arcanus.api_store.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.seguranca")
public record SegurancaProperties(int tentativasLogin, Duration janelaTentativas, Duration bloqueio) {
}
