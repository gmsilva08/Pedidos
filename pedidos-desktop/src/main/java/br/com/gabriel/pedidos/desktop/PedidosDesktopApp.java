package br.com.gabriel.pedidos.desktop;

import br.com.gabriel.pedidos.desktop.client.PedidoClient;
import br.com.gabriel.pedidos.desktop.ui.PedidoFrame;

import javax.swing.SwingUtilities;

public class PedidosDesktopApp {

    private static final String URL_PADRAO_API = "http://localhost:8080";

    public static void main(String[] args) {
        String baseUrl = System.getProperty("api.url", URL_PADRAO_API);
        PedidoClient client = new PedidoClient(baseUrl);

        SwingUtilities.invokeLater(() -> new PedidoFrame(client).setVisible(true));
    }
}