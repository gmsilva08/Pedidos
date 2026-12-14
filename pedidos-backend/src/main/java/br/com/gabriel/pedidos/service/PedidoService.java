package br.com.gabriel.pedidos.service;

import br.com.gabriel.pedidos.messaging.PedidoPublisher;
import br.com.gabriel.pedidos.model.Pedido;
import br.com.gabriel.pedidos.model.StatusPedido;
import br.com.gabriel.pedidos.repository.StatusPedidoRepository;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PedidoService {

    private final PedidoPublisher publisher;
    private final StatusPedidoRepository statusRepository;

    public PedidoService(PedidoPublisher publisher, StatusPedidoRepository statusRepository) {
        this.publisher = publisher;
        this.statusRepository = statusRepository;
    }

    public Pedido receber(Pedido pedido) {
        Pedido pedidoNormalizado = pedido.dataCriacao() == null
                ? new Pedido(pedido.id(), pedido.produto(), pedido.quantidade(), LocalDateTime.now())
                : pedido;

        statusRepository.salvar(StatusPedido.recebido(pedidoNormalizado.id()));
        try {
            publisher.publicar(pedidoNormalizado);
        } catch (AmqpException e) {
            statusRepository.remover(pedidoNormalizado.id());
            throw e;
        }
        return pedidoNormalizado;
    }

    public Optional<StatusPedido> consultarStatus(UUID idPedido) {
        return statusRepository.buscar(idPedido);
    }
}