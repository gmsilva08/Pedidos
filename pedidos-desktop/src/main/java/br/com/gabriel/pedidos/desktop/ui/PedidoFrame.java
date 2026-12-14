package br.com.gabriel.pedidos.desktop.ui;

import br.com.gabriel.pedidos.desktop.client.PedidoClient;
import br.com.gabriel.pedidos.desktop.client.PedidoClientException;
import br.com.gabriel.pedidos.desktop.model.Pedido;
import br.com.gabriel.pedidos.desktop.model.StatusPedidoResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public class PedidoFrame extends JFrame {

    private static final Logger log = LoggerFactory.getLogger(PedidoFrame.class);
    private static final int INTERVALO_POLLING_MS = 3_000;

    private final PedidoClient client;
    private final PedidoTableModel tableModel = new PedidoTableModel();

    private final JTextField campoProduto = new JTextField(20);
    private final JTextField campoQuantidade = new JTextField(5);
    private final JButton botaoEnviar = new JButton("Enviar Pedido");
    private final JLabel labelMensagem = new JLabel(" ");
    private final Timer timerPolling;

    /** Acessado apenas na EDT (callback do Timer e done() do SwingWorker). */
    private boolean consultaEmAndamento;

    public PedidoFrame(PedidoClient client) {
        super("Pedidos - Cliente Desktop");
        this.client = client;

        montarLayout();
        botaoEnviar.addActionListener(e -> enviarPedido());
        campoQuantidade.addActionListener(e -> enviarPedido());

        timerPolling = new Timer(INTERVALO_POLLING_MS, e -> consultarStatusPendentes());
        timerPolling.start();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                timerPolling.stop();
            }
        });
        pack();
        setLocationRelativeTo(null);
    }

    private void montarLayout() {
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formulario.add(new JLabel("Produto:"));
        formulario.add(campoProduto);
        formulario.add(new JLabel("Quantidade:"));
        formulario.add(campoQuantidade);
        formulario.add(botaoEnviar);

        JTable tabela = new JTable(tableModel);
        tabela.setFillsViewportHeight(true);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(280);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(300);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setPreferredSize(new Dimension(1000, 350));

        JPanel conteudo = new JPanel(new BorderLayout(0, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        conteudo.add(formulario, BorderLayout.NORTH);
        conteudo.add(scroll, BorderLayout.CENTER);
        conteudo.add(labelMensagem, BorderLayout.SOUTH);
        setContentPane(conteudo);
    }

    // ---------------------------------------------------------------- envio

    private void enviarPedido() {
        Optional<Integer> quantidade = lerQuantidade();
        if (quantidade.isEmpty()) {
            mostrarAviso("A quantidade deve ser um número inteiro.");
            campoQuantidade.requestFocusInWindow();
            return;
        }

        Pedido pedido = Pedido.novo(campoProduto.getText().trim(), quantidade.get());
        botaoEnviar.setEnabled(false);
        labelMensagem.setText("Enviando pedido...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws PedidoClientException {
                client.enviar(pedido);
                return null;
            }

            @Override
            protected void done() {
                botaoEnviar.setEnabled(true);
                try {
                    get();
                    tableModel.adicionar(pedido);
                    limparFormulario();
                    labelMensagem.setText("Pedido " + pedido.id() + " enviado.");
                } catch (ExecutionException e) {
                    log.warn("Falha ao enviar pedido {}", pedido.id(), e.getCause());
                    labelMensagem.setText(" ");
                    mostrarErro(e.getCause().getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private Optional<Integer> lerQuantidade() {
        try {
            return Optional.of(Integer.parseInt(campoQuantidade.getText().trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private void limparFormulario() {
        campoProduto.setText("");
        campoQuantidade.setText("");
        campoProduto.requestFocusInWindow();
    }

    // -------------------------------------------------------------- polling

    private void consultarStatusPendentes() {
        if (consultaEmAndamento) {
            return;
        }
        List<UUID> pendentes = tableModel.idsAguardandoProcesso();
        if (pendentes.isEmpty()) {
            return;
        }
        consultaEmAndamento = true;

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                for (UUID id : pendentes) {
                    try {
                        Optional<StatusPedidoResponse> resposta = client.consultarStatus(id);
                        if (resposta.isEmpty()) {
                            SwingUtilities.invokeLater(() -> tableModel.atualizarStatus(
                                    id, "DESCONHECIDO", "Pedido não encontrado no servidor"));
                        } else if (resposta.get().isFinalizado()) {
                            StatusPedidoResponse status = resposta.get();
                            SwingUtilities.invokeLater(() -> tableModel.atualizarStatus(
                                    id, status.status(), status.mensagemErro()));
                        }
                    } catch (PedidoClientException e) {
                        log.warn("Não foi possível consultar o status do pedido {}: {}", id, e.getMessage());
                        return false;
                    }
                }
                return true;
            }

            @Override
            protected void done() {
                consultaEmAndamento = false;
                try {
                    boolean sucesso = get();
                    if (!sucesso) {
                        labelMensagem.setText("Servidor indisponível. Os status serão atualizados quando ele voltar.");
                    } else if (labelMensagem.getText().startsWith("Servidor indisponível")) {
                        labelMensagem.setText(" ");
                    }
                } catch (ExecutionException e) {
                    log.error("Erro inesperado no polling de status", e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------ mensagens

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro ao enviar pedido", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}