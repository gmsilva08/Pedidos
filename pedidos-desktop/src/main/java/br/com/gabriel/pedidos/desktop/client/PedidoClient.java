package br.com.gabriel.pedidos.desktop.client;

import br.com.gabriel.pedidos.desktop.model.ErroResponse;
import br.com.gabriel.pedidos.desktop.model.Pedido;
import br.com.gabriel.pedidos.desktop.model.StatusPedidoResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public class PedidoClient {

    private static final Logger log = LoggerFactory.getLogger(PedidoClient.class);
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public PedidoClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    public void enviar(Pedido pedido) throws PedidoClientException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/pedidos"))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(paraJson(pedido)))
                .build();

        HttpResponse<String> response = executar(request);
        if (response.statusCode() != 202) {
            throw new PedidoClientException(extrairMensagemDeErro(response));
        }
        log.info("Pedido {} enviado com sucesso", pedido.id());
    }

    public Optional<StatusPedidoResponse> consultarStatus(UUID idPedido) throws PedidoClientException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/api/pedidos/status/" + idPedido))
                .timeout(TIMEOUT)
                .GET()
                .build();

        HttpResponse<String> response = executar(request);
        return switch (response.statusCode()) {
            case 200 -> Optional.of(deJson(response.body(), StatusPedidoResponse.class));
            case 404 -> Optional.empty();
            default -> throw new PedidoClientException(extrairMensagemDeErro(response));
        };
    }

    private HttpResponse<String> executar(HttpRequest request) throws PedidoClientException {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (ConnectException | HttpTimeoutException e) {
            log.warn("Servidor indisponível em {}: {}", baseUrl, e.getMessage());
            throw new PedidoClientException("Servidor indisponível. Verifique se o backend está em execução.", e);
        } catch (IOException e) {
            log.error("Falha de comunicação com o servidor", e);
            throw new PedidoClientException("Falha de comunicação com o servidor.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PedidoClientException("Requisição interrompida.", e);
        }
    }

    private String extrairMensagemDeErro(HttpResponse<String> response) {
        try {
            ErroResponse erro = objectMapper.readValue(response.body(), ErroResponse.class);
            if (erro.detalhes() == null || erro.detalhes().isEmpty()) {
                return erro.mensagem();
            }
            return erro.mensagem() + ":\n- " + String.join("\n- ", erro.detalhes());
        } catch (JsonProcessingException | IllegalArgumentException e) {
            return "Erro inesperado do servidor (HTTP " + response.statusCode() + ").";
        }
    }

    private String paraJson(Object objeto) throws PedidoClientException {
        try {
            return objectMapper.writeValueAsString(objeto);
        } catch (JsonProcessingException e) {
            throw new PedidoClientException("Erro ao serializar o pedido.", e);
        }
    }

    private <T> T deJson(String json, Class<T> tipo) throws PedidoClientException {
        try {
            return objectMapper.readValue(json, tipo);
        } catch (JsonProcessingException e) {
            throw new PedidoClientException("Resposta inválida do servidor.", e);
        }
    }
}