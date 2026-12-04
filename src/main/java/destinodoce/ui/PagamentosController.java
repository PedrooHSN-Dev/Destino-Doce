package destinodoce.ui;

import destinodoce.modelo.FormaPagamento;
import destinodoce.modelo.Pedido;
import destinodoce.repositorio.PedidoRepositorio;
import destinodoce.servico.PedidoService;
import destinodoce.servico.ValidacaoException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.List;

public class PagamentosController {

    @FXML private TableView<Pedido> tabelaPedidos;
    @FXML private TableColumn<Pedido, String> colunaPedido;
    @FXML private TableColumn<Pedido, String> colunaCliente;
    @FXML private TableColumn<Pedido, String> colunaTotal;
    @FXML private TableColumn<Pedido, String> colunaPago;
    @FXML private TableColumn<Pedido, String> colunaSaldo;

    @FXML private Label rotuloPedidoSelecionado;
    @FXML private Label rotuloSaldoAtual;
    @FXML private ComboBox<FormaPagamento> campoFormaPagamento;
    @FXML private TextField campoValor;
    @FXML private Label rotuloMensagem;

    private final PedidoRepositorio pedidoRepositorio = new PedidoRepositorio();
    private final PedidoService pedidoService = new PedidoService(pedidoRepositorio);

    private Pedido pedidoSelecionado;

    @FXML
    public void initialize() {
        colunaPedido.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty("#" + d.getValue().getId()));
        colunaCliente.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                d.getValue().getCliente() == null ? "-" : d.getValue().getCliente().getNome()));
        colunaTotal.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(Formatadores.moeda(d.getValue().calcularTotal())));
        colunaPago.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                Formatadores.moeda(d.getValue().calcularValorPago())));
        colunaSaldo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
                Formatadores.moeda(d.getValue().calcularSaldoPendente())));

        campoFormaPagamento.setItems(FXCollections.observableArrayList(FormaPagamento.values()));

        tabelaPedidos.getSelectionModel().selectedItemProperty()
                .addListener((obs, antigo, novo) -> selecionarPedido(novo));

        carregar();
    }

    @FXML
    private void carregar() {
        List<Pedido> pedidos = pedidoRepositorio.listarComSaldoPendente();
        tabelaPedidos.setItems(FXCollections.observableArrayList(pedidos));
        selecionarPedido(pedidos.isEmpty() ? null : pedidos.get(0));
        if (!pedidos.isEmpty()) {
            tabelaPedidos.getSelectionModel().selectFirst();
        }
    }

    private void selecionarPedido(Pedido pedido) {
        pedidoSelecionado = pedido;
        if (pedido == null) {
            rotuloPedidoSelecionado.setText("Nenhum pedido com saldo pendente.");
            rotuloSaldoAtual.setText("");
            return;
        }
        String cliente = pedido.getCliente() == null ? "" : " - " + pedido.getCliente().getNome();
        rotuloPedidoSelecionado.setText("Pedido #" + pedido.getId() + cliente);
        rotuloSaldoAtual.setText("Saldo pendente: " + Formatadores.moeda(pedido.calcularSaldoPendente()));
        limparMensagem();
    }

    @FXML
    private void registrarPagamento() {
        try {
            if (pedidoSelecionado == null) {
                throw new ValidacaoException("Selecione um pedido na lista.");
            }
            FormaPagamento forma = campoFormaPagamento.getValue();
            if (forma == null) {
                throw new ValidacaoException("Selecione a condição de pagamento.");
            }
            BigDecimal valor = lerValor(campoValor.getText());

            pedidoService.registrarPagamento(pedidoSelecionado, forma, valor);

            campoValor.clear();
            campoFormaPagamento.getSelectionModel().clearSelection();
            carregar();
        } catch (RuntimeException e) {
            mostrarErro(e.getMessage());
        }
    }

    private BigDecimal lerValor(String texto) {
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(",", "."));
            if (valor.signum() <= 0) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Informe um valor recebido válido (ex.: 20,00).");
        }
    }

    private void mostrarErro(String mensagem) {
        rotuloMensagem.setText(mensagem);
    }

    private void limparMensagem() {
        rotuloMensagem.setText("");
    }
}
