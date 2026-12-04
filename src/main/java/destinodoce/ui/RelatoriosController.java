package destinodoce.ui;

import destinodoce.modelo.Produto;
import destinodoce.repositorio.PedidoRepositorio;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class RelatoriosController {

    @FXML private DatePicker campoInicio;
    @FXML private DatePicker campoFim;
    @FXML private Label rotuloResumoPeriodo;

    @FXML private TableView<LinhaProduto> tabelaProdutos;
    @FXML private TableColumn<LinhaProduto, String> colunaProduto;
    @FXML private TableColumn<LinhaProduto, String> colunaQuantidade;

    private final PedidoRepositorio pedidoRepositorio = new PedidoRepositorio();

    @FXML
    public void initialize() {
        colunaProduto.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().nome()));
        colunaQuantidade.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().quantidade())));

        campoInicio.setValue(LocalDate.now().withDayOfMonth(1));
        campoFim.setValue(LocalDate.now());

        carregarProdutosMaisVendidos();
        gerarRelatorioPeriodo();
    }

    @FXML
    private void gerarRelatorioPeriodo() {
        LocalDate inicio = campoInicio.getValue();
        LocalDate fim = campoFim.getValue();
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            rotuloResumoPeriodo.setText("Selecione um período válido (data inicial não pode ser depois da final).");
            return;
        }

        LocalDateTime inicioDoDia = inicio.atStartOfDay();
        LocalDateTime fimDoDia = fim.atTime(23, 59, 59);

        var totalVendido = pedidoRepositorio.totalVendidoNoPeriodo(inicioDoDia, fimDoDia);
        var totalRecebido = pedidoRepositorio.totalRecebidoNoPeriodo(inicioDoDia, fimDoDia);
        var totalPendente = totalVendido.subtract(totalRecebido);

        rotuloResumoPeriodo.setText(
                "Vendido no período: " + Formatadores.moeda(totalVendido)
                        + "   |   Recebido: " + Formatadores.moeda(totalRecebido)
                        + "   |   Pendente: " + Formatadores.moeda(totalPendente));
    }

    @FXML
    private void carregarProdutosMaisVendidos() {
        List<Object[]> resultado = pedidoRepositorio.produtosMaisVendidos();
        var linhas = resultado.stream()
                .map(linha -> new LinhaProduto(((Produto) linha[0]).getNomeCompleto(), ((Number) linha[1]).longValue()))
                .toList();
        tabelaProdutos.setItems(FXCollections.observableArrayList(linhas));
    }

    private record LinhaProduto(String nome, long quantidade) {
    }
}
