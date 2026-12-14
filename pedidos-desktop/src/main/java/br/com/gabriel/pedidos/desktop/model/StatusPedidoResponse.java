package br.com.gabriel.pedidos.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StatusPedidoResponse(UUID idPedido, String status,
                                   LocalDateTime dataProcessamento, String mensagemErro) {

    public boolean isFinalizado() {
        return "SUCESSO".equals(status) || "FALHA".equals(status);
    }
}