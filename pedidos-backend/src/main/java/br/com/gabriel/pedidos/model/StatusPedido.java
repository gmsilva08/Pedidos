package br.com.gabriel.pedidos.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record StatusPedido(
        UUID idPedido,
        StatusProcessamento status,
        LocalDateTime dataProcessamento,
        String mensagemErro) {

    public static StatusPedido sucesso(UUID idPedido) {
        return new StatusPedido(idPedido, StatusProcessamento.SUCESSO, LocalDateTime.now(), null);
    }

    public static StatusPedido falha(UUID idPedido, String mensagemErro) {
        return new StatusPedido(idPedido, StatusProcessamento.FALHA, LocalDateTime.now(), mensagemErro);
    }

    public static StatusPedido recebido(UUID idPedido) {
        return new StatusPedido(idPedido, StatusProcessamento.RECEBIDO, null, null);
    }

    public static StatusPedido processando(UUID idPedido) {
        return new StatusPedido(idPedido, StatusProcessamento.PROCESSANDO, null, null);
    }
}