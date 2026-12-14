package br.com.gabriel.pedidos.desktop.client;

public class PedidoClientException extends Exception {

    public PedidoClientException(String mensagem) {
        super(mensagem);
    }

    public PedidoClientException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}