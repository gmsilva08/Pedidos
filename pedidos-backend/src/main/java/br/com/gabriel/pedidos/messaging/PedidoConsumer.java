package br.com.gabriel.pedidos.messaging;

import br.com.gabriel.pedidos.exception.ExcecaoDeProcessamento;
import br.com.gabriel.pedidos.model.Pedido;
import br.com.gabriel.pedidos.model.StatusPedido;
import br.com.gabriel.pedidos.repository.StatusPedidoRepository;
import br.com.gabriel.pedidos.service.ProcessadorPedidoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PedidoConsumer {

    private static final Logger log = LoggerFactory.getLogger(PedidoConsumer.class);

    private final ProcessadorPedidoService processador;
    private final StatusPublisher statusPublisher;
    private final StatusPedidoRepository statusRepository;

    public PedidoConsumer(ProcessadorPedidoService processador,
                          StatusPublisher statusPublisher,
                          StatusPedidoRepository statusRepository) {
        this.processador = processador;
        this.statusPublisher = statusPublisher;
        this.statusRepository = statusRepository;
    }

    @RabbitListener(queues = "${app.filas.entrada}")
    public void consumir(Pedido pedido) {
        log.info("Início do processamento do pedido {} ({} x {})",
                pedido.id(), pedido.quantidade(), pedido.produto());
        statusRepository.salvar(StatusPedido.processando(pedido.id()));
        try {
            processador.processar(pedido);
            StatusPedido sucesso = StatusPedido.sucesso(pedido.id());
            statusRepository.salvar(sucesso);
            statusPublisher.publicarSucesso(sucesso);
            log.info("Fim do processamento do pedido {}: SUCESSO", pedido.id());
        } catch (ExcecaoDeProcessamento e) {
            log.error("Fim do processamento do pedido {}: FALHA - {}", pedido.id(), e.getMessage());
            StatusPedido falha = StatusPedido.falha(pedido.id(), e.getMessage());
            statusRepository.salvar(falha);
            statusPublisher.publicarFalha(falha);
            throw new AmqpRejectAndDontRequeueException("Pedido " + pedido.id() + " rejeitado e enviado para a DLQ", e);
        }
    }
}