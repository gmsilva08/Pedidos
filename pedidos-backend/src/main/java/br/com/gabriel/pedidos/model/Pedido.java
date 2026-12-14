package br.com.gabriel.pedidos.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.UUID;

public record Pedido(
        @NotNull(message = "id é obrigatório") UUID id,
        @NotBlank(message = "produto não pode ser vazio") String produto,
        @Positive(message = "quantidade deve ser maior que zero") int quantidade,
        LocalDateTime dataCriacao) {
}