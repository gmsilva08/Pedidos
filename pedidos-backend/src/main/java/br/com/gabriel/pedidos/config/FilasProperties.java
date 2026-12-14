package br.com.gabriel.pedidos.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.filas")
public record FilasProperties(
        @NotBlank String entrada,
        @NotBlank String entradaDlq,
        @NotBlank String statusSucesso,
        @NotBlank String statusFalha) {
}