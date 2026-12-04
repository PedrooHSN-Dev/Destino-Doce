package destinodoce.ui;

import destinodoce.modelo.Pedido;
import destinodoce.modelo.StatusPedido;
import destinodoce.modelo.TipoPedido;
import destinodoce.repositorio.PedidoRepositorio;
import destinodoce.servico.PedidoService;
import destinodoce.servico.ValidacaoException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class PainelController {

    @FXML private Label rotuloResumo;

    @FXML private TextField campoPesquisaCliente;
    @FXML private ComboBox<TipoPedido> campoFiltroTipo;
    @FXML private ComboBox<StatusPedido> campoFiltroStatus;

    @FXML private TableView<LinhaPedido> tabelaPedidos;
    @FXML private TableColumn<LinhaPedido, String> colunaId;
    @FXML private TableColumn<LinhaPedido, String> colunaTipo;
    @FXML private TableColumn<LinhaPedido, String> colunaCliente;
    @FXML private TableColumn<LinhaPedido, String> colunaTotal;
    @FXML private TableColumn<LinhaPedido, String> colunaStatus;
    @FXML private TableColumn<LinhaPedido, String> colunaData;

    @FXML private Label rotuloPedidoSelecionado;
    @FXML private ComboBox<StatusPedido> campoNovoStatus;
    @FXML private Label rotuloMensagem;

    private final PedidoRepositorio pedidoRepositorio = new PedidoRepositorio();
    private final PedidoService pedidoService = new PedidoService(pedidoRepositorio);

    @FXML
    public void initialize() {
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colunaCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colunaTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colunaStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colunaData.setCellValueFactory(new PropertyValueFactory<>("data"));

        campoFiltroTipo.setItems(FXCollections.observableArrayList(TipoPedido.values()));
        campoFiltroStatus.setItems(FXCollections.observableArrayList(StatusPedido.values()));
        campoNovoStatus.setItems(FXCollections.observableArrayList(StatusPedido.values()));

        tabelaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, selecionado) -> {
            if (selecionado == null) {
                rotuloPedidoSelecionado.setText("Selecione um pedido na tabela acima.");
                campoNovoStatus.setValue(null);
            } else {
                rotuloPedidoSelecionado.setText("Pedido nº " + selecionado.getId()
                        + " - status atual: " + selecionado.getStatus());
                campoNovoStatus.setValue(StatusPedido.valueOf(selecionado.getStatus()));
            }
            rotuloMensagem.setText("");
        });

        carregar(pedidoRepositorio.listarTodos());
    }

    @FXML
    private void filtrar() {
        String nomeCliente = campoPesquisaCliente.getText() == null ? "" : campoPesquisaCliente.getText().trim();
        TipoPedido tipo = campoFiltroTipo.getValue();
        StatusPedido status = campoFiltroStatus.getValue();

        List<Pedido> base = nomeCliente.isEmpty()
                ? pedidoRepositorio.listarTodos()
                : pedidoRepositorio.pesquisarPorNomeCliente(nomeCliente);

        List<Pedido> filtrados = base.stream()
                .filter(p -> tipo == null || p.getTipo() == tipo)
                .filter(p -> status == null || p.getStatus() == status)
                .toList();

        carregar(filtrados);
    }

    @FXML
    private void limparFiltros() {
        campoPesquisaCliente.setText("");
        campoFiltroTipo.setValue(null);
        campoFiltroStatus.setValue(null);
        carregar(pedidoRepositorio.listarTodos());
    }

    @FXML
    private void atualizarStatus() {
        rotuloMensagem.setText("");

        LinhaPedido selecionado = tabelaPedidos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            rotuloMensagem.setText("Selecione um pedido na tabela antes de atualizar o status.");
            return;
        }

        StatusPedido novoStatus = campoNovoStatus.getValue();
        if (novoStatus == null) {
            rotuloMensagem.setText("Escolha o novo status.");
            return;
        }

        try {
            Long id = Long.valueOf(selecionado.getId());
            Optional<Pedido> pedido = pedidoRepositorio.buscarPorId(id);
            if (pedido.isEmpty()) {
                rotuloMensagem.setText("Pedido não encontrado (pode ter sido excluído).");
                return;
            }
            pedidoService.alterarStatus(pedido.get(), novoStatus);
            carregar(pedidoRepositorio.listarTodos());
            new Alert(Alert.AlertType.INFORMATION,
                    "Status do pedido nº " + id + " atualizado para " + novoStatus + ".").showAndWait();
        } catch (ValidacaoException e) {
            rotuloMensagem.setText(e.getMessage());
        }
    }

    private void carregar(List<Pedido> pedidosParaExibir) {
        int totalDePedidos = pedidoRepositorio.listarTodos().size();

        LocalDateTime inicioDoMes = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();
        BigDecimal totalDoMes = pedidoRepositorio.totalVendidoNoPeriodo(inicioDoMes, LocalDateTime.now());
        rotuloResumo.setText("Pedidos registrados: " + totalDePedidos
                + "   |   Vendido neste mês: " + Formatadores.moeda(totalDoMes));

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        var linhas = pedidosParaExibir.stream()
                .map(p -> new LinhaPedido(
                        String.valueOf(p.getId()),
                        p.getTipo().toString(),
                        p.getCliente() == null ? "-" : p.getCliente().getNome(),
                        Formatadores.moeda(p.calcularTotal()),
                        p.getStatus().toString(),
                        p.getData().format(formato)))
                .toList();

        tabelaPedidos.setItems(FXCollections.observableArrayList(linhas));
        rotuloPedidoSelecionado.setText("Selecione um pedido na tabela acima.");
        campoNovoStatus.setValue(null);
    }

    public static class LinhaPedido {
        private final String id;
        private final String tipo;
        private final String cliente;
        private final String total;
        private final String status;
        private final String data;

        public LinhaPedido(String id, String tipo, String cliente, String total, String status, String data) {
            this.id = id;
            this.tipo = tipo;
            this.cliente = cliente;
            this.total = total;
            this.status = status;
            this.data = data;
        }

        public String getId() { return id; }
        public String getTipo() { return tipo; }
        public String getCliente() { return cliente; }
        public String getTotal() { return total; }
        public String getStatus() { return status; }
        public String getData() { return data; }
    }
}
