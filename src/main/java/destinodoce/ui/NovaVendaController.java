package destinodoce.ui;

import destinodoce.modelo.*;
import destinodoce.repositorio.ClienteRepositorio;
import destinodoce.repositorio.ProdutoRepositorio;
import destinodoce.servico.PedidoService;
import destinodoce.servico.ValidacaoException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class NovaVendaController {

    @FXML private Label rotuloTitulo;
    @FXML private ComboBox<Cliente> campoCliente;
    @FXML private ComboBox<ModalidadeEntrega> campoModalidade;
    @FXML private Label rotuloDataEntrega;
    @FXML private DatePicker campoDataEntrega;

    @FXML private ComboBox<Produto> campoProduto;
    @FXML private Spinner<Integer> campoQuantidade;
    @FXML private TableView<ItemPedido> tabelaItens;
    @FXML private TableColumn<ItemPedido, String> colunaItemProduto;
    @FXML private TableColumn<ItemPedido, String> colunaItemQuantidade;
    @FXML private TableColumn<ItemPedido, String> colunaItemPrecoUnitario;
    @FXML private TableColumn<ItemPedido, String> colunaItemSubtotal;

    @FXML private Label rotuloTotal;
    @FXML private ComboBox<FormaPagamento> campoFormaPagamento;
    @FXML private TextField campoValorPago;
    @FXML private Label rotuloMensagem;

    private final ClienteRepositorio clienteRepositorio = new ClienteRepositorio();
    private final ProdutoRepositorio produtoRepositorio = new ProdutoRepositorio();
    private final PedidoService pedidoService = new PedidoService();

    private final ObservableList<ItemPedido> itens = FXCollections.observableArrayList();
    private TipoPedido tipo = TipoPedido.VENDA_IMEDIATA;

    @FXML
    public void initialize() {
        campoCliente.setItems(FXCollections.observableArrayList(clienteRepositorio.listarTodos()));
        campoProduto.setItems(FXCollections.observableArrayList(produtoRepositorio.listarAtivos()));
        campoModalidade.setItems(FXCollections.observableArrayList(ModalidadeEntrega.values()));
        campoFormaPagamento.setItems(FXCollections.observableArrayList(FormaPagamento.values()));
        campoQuantidade.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 999, 1));

        colunaItemProduto.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getProduto().getNomeCompleto()));
        colunaItemQuantidade.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getQuantidade())));
        colunaItemPrecoUnitario.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(Formatadores.moeda(d.getValue().getPrecoUnitario())));
        colunaItemSubtotal.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(Formatadores.moeda(d.getValue().calcularSubtotal())));

        tabelaItens.setItems(itens);
        itens.addListener((javafx.collections.ListChangeListener<ItemPedido>) c -> atualizarTotal());
        atualizarTotal();
    }

    public void configurar(TipoPedido tipo) {
        this.tipo = tipo;
        boolean encomenda = tipo == TipoPedido.ENCOMENDA;
        rotuloTitulo.setText(encomenda ? "Nova encomenda" : "Nova venda imediata");
        rotuloDataEntrega.setVisible(encomenda);
        campoDataEntrega.setVisible(encomenda);
        campoDataEntrega.setManaged(encomenda);
    }

    @FXML
    private void adicionarItem() {
        Produto produto = campoProduto.getValue();
        if (produto == null) {
            mostrarErro("Selecione um produto.");
            return;
        }
        int quantidade = campoQuantidade.getValue();
        itens.add(new ItemPedido(produto, quantidade));
        limparMensagem();
    }

    @FXML
    private void removerItem() {
        ItemPedido selecionado = tabelaItens.getSelectionModel().getSelectedItem();
        if (selecionado != null) {
            itens.remove(selecionado);
        }
    }

    @FXML
    private void salvarPedido() {
        try {
            Cliente cliente = campoCliente.getValue();
            ModalidadeEntrega modalidade = campoModalidade.getValue();
            java.time.LocalDate dataEntrega = tipo == TipoPedido.ENCOMENDA ? campoDataEntrega.getValue() : null;

            List<ItemPedido> copiaDosItens = new ArrayList<>(itens);

            Pedido pedido = pedidoService.criarPedido(tipo, cliente, copiaDosItens, dataEntrega, modalidade, null);

            String textoValorPago = campoValorPago.getText();
            if (textoValorPago != null && !textoValorPago.isBlank()) {
                FormaPagamento forma = campoFormaPagamento.getValue();
                if (forma == null) {
                    throw new ValidacaoException("Selecione a forma de pagamento para registrar o valor pago.");
                }
                BigDecimal valorPago = lerValor(textoValorPago);
                pedidoService.registrarPagamento(pedido, forma, valorPago);
            }

            mostrarSucesso("Pedido nº " + pedido.getId() + " salvo com sucesso. Total: "
                    + Formatadores.moeda(pedido.calcularTotal()));
            limparFormulario();
        } catch (ValidacaoException | IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void limparFormulario() {
        itens.clear();
        campoCliente.getSelectionModel().clearSelection();
        campoModalidade.getSelectionModel().clearSelection();
        campoDataEntrega.setValue(null);
        campoFormaPagamento.getSelectionModel().clearSelection();
        campoValorPago.clear();
    }

    private void atualizarTotal() {
        BigDecimal total = itens.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        rotuloTotal.setText("Total: " + Formatadores.moeda(total));
    }

    private BigDecimal lerValor(String texto) {
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(",", "."));
            if (valor.signum() <= 0) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Informe um valor pago válido (ex.: 20,00).");
        }
    }

    private void mostrarErro(String mensagem) {
        rotuloMensagem.getStyleClass().setAll("mensagem-erro");
        rotuloMensagem.setText(mensagem);
    }

    private void mostrarSucesso(String mensagem) {
        rotuloMensagem.getStyleClass().clear();
        rotuloMensagem.setText(mensagem);
    }

    private void limparMensagem() {
        rotuloMensagem.setText("");
    }
}
