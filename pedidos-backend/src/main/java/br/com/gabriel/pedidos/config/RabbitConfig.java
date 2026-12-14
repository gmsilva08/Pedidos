package br.com.gabriel.pedidos.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String DLX = "pedidos.dlx.gabriel";

    /** Exchange que recebe as mensagens rejeitadas da fila de entrada. */
    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    /** Fila de entrada: mensagens rejeitadas vão para a DLX com a routing key da DLQ. */
    @Bean
    Queue filaEntrada(FilasProperties filas) {
        return QueueBuilder.durable(filas.entrada())
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(filas.entradaDlq())
                .build();
    }

    @Bean
    Queue filaEntradaDlq(FilasProperties filas) {
        return QueueBuilder.durable(filas.entradaDlq()).build();
    }

    @Bean
    Binding bindingDlq(Queue filaEntradaDlq, DirectExchange deadLetterExchange, FilasProperties filas) {
        return BindingBuilder.bind(filaEntradaDlq).to(deadLetterExchange).with(filas.entradaDlq());
    }

    @Bean
    Queue filaStatusSucesso(FilasProperties filas) {
        return QueueBuilder.durable(filas.statusSucesso()).build();
    }

    @Bean
    Queue filaStatusFalha(FilasProperties filas) {
        return QueueBuilder.durable(filas.statusFalha()).build();
    }

    /** Serializa/desserializa as mensagens como JSON (Jackson 3, Spring Boot 4). */
    @Bean
    MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}