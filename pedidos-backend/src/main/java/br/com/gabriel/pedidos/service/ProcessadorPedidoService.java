package br.com.gabriel.pedidos.service;

import br.com.gabriel.pedidos.exception.ExcecaoDeProcessamento;
import br.com.gabriel.pedidos.model.Pedido;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class ProcessadorPedidoService {

    private static final double CHANCE_DE_FALHA = 0.2;
    private static final long TEMPO_MINIMO_MS = 1_000;
    private static final long TEMPO_MAXIMO_MS = 3_000;

    public void processar(Pedido pedido) {
        simularTempoDeProcessamento(pedido);

        if (ThreadLocalRandom.current().nextDouble() < CHANCE_DE_FALHA) {
            throw new ExcecaoDeProcessamento("Falha simulada ao processar o pedido " + pedido.id());
        }
    }

    private void simularTempoDeProcessamento(Pedido pedido) {
        long tempo = ThreadLocalRandom.current().nextLong(TEMPO_MINIMO_MS, TEMPO_MAXIMO_MS + 1);
        try {
            Thread.sleep(tempo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExcecaoDeProcessamento("Processamento do pedido " + pedido.id() + " interrompido", e);
        }
    }
}