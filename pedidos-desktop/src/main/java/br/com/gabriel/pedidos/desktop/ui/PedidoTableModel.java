package br.com.gabriel.pedidos.desktop.ui;

import br.com.gabriel.pedidos.desktop.model.Pedido;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Modelo da tabela de pedidos. Deve ser acessado somente pela Event Dispatch Thread (EDT).
 */
public class PedidoTableModel extends AbstractTableModel {

    public static final String STATUS_AGUARDANDO = "ENVIADO, AGUARDANDO PROCESSO";

    private static final String[] COLUNAS = {"ID", "Produto", "Quantidade", "Status", "Detalhe"};

    private final List<LinhaPedido> linhas = new ArrayList<>();
    private final Map<UUID, Integer> indicePorId = new HashMap<>();

    public void adicionar(Pedido pedido) {
        int indice = linhas.size();
        linhas.add(new LinhaPedido(pedido.id(), pedido.produto(), pedido.quantidade(), STATUS_AGUARDANDO, ""));
        indicePorId.put(pedido.id(), indice);
        fireTableRowsInserted(indice, indice);
    }

    public void atualizarStatus(UUID idPedido, String status, String detalhe) {
        Integer indice = indicePorId.get(idPedido);
        if (indice == null) {
            return;
        }
        LinhaPedido atual = linhas.get(indice);
        linhas.set(indice, new LinhaPedido(atual.id(), atual.produto(), atual.quantidade(), status,
                detalhe == null ? "" : detalhe));
        fireTableRowsUpdated(indice, indice);
    }

    public List<UUID> idsAguardandoProcesso() {
        return linhas.stream()
                .filter(linha -> STATUS_AGUARDANDO.equals(linha.status()))
                .map(LinhaPedido::id)
                .toList();
    }

    @Override
    public int getRowCount() {
        return linhas.size();
    }

    @Override
    public int getColumnCount() {
        return COLUNAS.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return COLUNAS[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        LinhaPedido pedido = linhas.get(linha);
        return switch (coluna) {
            case 0 -> pedido.id();
            case 1 -> pedido.produto();
            case 2 -> pedido.quantidade();
            case 3 -> pedido.status();
            case 4 -> pedido.detalhe();
            default -> throw new IllegalArgumentException("Coluna inválida: " + coluna);
        };
    }

    private record LinhaPedido(UUID id, String produto, int quantidade, String status, String detalhe) {
    }
}