package br.com.gabriel.pedidos.messaging;

import br.com.gabriel.pedidos.config.FilasProperties;
import br.com.gabriel.pedidos.model.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class PedidoPublisherTest {

    private static final String FILA_ENTRADA = "pedidos.entrada.teste";

    private static final FilasProperties FILAS = new FilasProperties(
            FILA_ENTRADA, "pedidos.entrada.teste.dlq",
            "pedidos.status.sucesso.teste", "pedidos.status.falha.teste");

    @Mock
    private AmqpTemplate amqpTemplate;

    private PedidoPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new PedidoPublisher(amqpTemplate, FILAS);
    }

    @Test
    @DisplayName("Deve publicar o pedido na fila de entrada configurada")
    void devePublicarPedidoNaFilaDeEntrada() {
        Pedido pedido = novoPedido();

        publisher.publicar(pedido);

        verify(amqpTemplate).convertAndSend(FILA_ENTRADA, pedido);
        verifyNoMoreInteractions(amqpTemplate);
    }

    @Test
    @DisplayName("Deve propagar a exceção quando o RabbitMQ estiver indisponível")
    void devePropagarExcecaoQuandoRabbitIndisponivel() {
        Pedido pedido = novoPedido();
        doThrow(new AmqpConnectException(new RuntimeException("broker offline")))
                .when(amqpTemplate).convertAndSend(anyString(), any(Object.class));

        assertThatThrownBy(() -> publisher.publicar(pedido))
                .isInstanceOf(AmqpException.class);
    }

    private Pedido novoPedido() {
        return new Pedido(UUID.randomUUID(), "Teclado", 2, LocalDateTime.now());
    }
}