package br.com.gabriel.pedidos.messaging;

import br.com.gabriel.pedidos.config.FilasProperties;
import br.com.gabriel.pedidos.model.StatusPedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class StatusPublisher {

    private static final Logger log = LoggerFactory.getLogger(StatusPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final FilasProperties filas;

    public StatusPublisher(RabbitTemplate rabbitTemplate, FilasProperties filas) {
        this.rabbitTemplate = rabbitTemplate;
        this.filas = filas;
    }

    public void publicarSucesso(StatusPedido status) {
        rabbitTemplate.convertAndSend(filas.statusSucesso(), status);
        log.info("Status SUCESSO do pedido {} publicado em {}", status.idPedido(), filas.statusSucesso());
    }

    public void publicarFalha(StatusPedido status) {
        rabbitTemplate.convertAndSend(filas.statusFalha(), status);
        log.info("Status FALHA do pedido {} publicado em {}", status.idPedido(), filas.statusFalha());
    }
}