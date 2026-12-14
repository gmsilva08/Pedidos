package br.com.gabriel.pedidos.repository;

import br.com.gabriel.pedidos.model.StatusPedido;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class StatusPedidoRepository {

    private final Map<UUID, StatusPedido> statusPorPedido = new ConcurrentHashMap<>();

    public void salvar(StatusPedido status) {
        statusPorPedido.put(status.idPedido(), status);
    }

    public Optional<StatusPedido> buscar(UUID idPedido) {
        return Optional.ofNullable(statusPorPedido.get(idPedido));
    }

    public void remover(UUID idPedido) {
        statusPorPedido.remove(idPedido);
    }
}