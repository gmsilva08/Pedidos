package br.com.gabriel.pedidos.desktop.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record Pedido(UUID id, String produto, int quantidade, LocalDateTime dataCriacao) {

    public static Pedido novo(String produto, int quantidade) {
        return new Pedido(UUID.randomUUID(), produto, quantidade, LocalDateTime.now());
    }
}