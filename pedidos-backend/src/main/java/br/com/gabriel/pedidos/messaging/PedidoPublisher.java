package br.com.gabriel.pedidos.messaging;

import br.com.gabriel.pedidos.config.FilasProperties;
import br.com.gabriel.pedidos.model.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;

@Component
public class PedidoPublisher {

    private static final Logger log = LoggerFactory.getLogger(PedidoPublisher.class);

    private final AmqpTemplate amqpTemplate;
    private final FilasProperties filas;

    public PedidoPublisher(AmqpTemplate amqpTemplate, FilasProperties filas) {
        this.amqpTemplate = amqpTemplate;
        this.filas = filas;
    }

    public void publicar(Pedido pedido) {
        amqpTemplate.convertAndSend(filas.entrada(), pedido);
        log.info("Pedido {} publicado na fila {}", pedido.id(), filas.entrada());
    }
}