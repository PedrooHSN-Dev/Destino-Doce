package destinodoce.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainViewController {

    @FXML
    private StackPane areaConteudo;

    @FXML
    public void initialize() {
        abrirPainel();
    }

    @FXML
    private void abrirPainel() {
        carregarTela("/destinodoce/ui/PainelView.fxml");
    }

    @FXML
    private void abrirNovaVenda() {
        NovaVendaController controller = (NovaVendaController) carregarTela("/destinodoce/ui/NovaVendaView.fxml");
        if (controller != null) {
            controller.configurar(destinodoce.modelo.TipoPedido.VENDA_IMEDIATA);
        }
    }

    @FXML
    private void abrirNovaEncomenda() {
        NovaVendaController controller = (NovaVendaController) carregarTela("/destinodoce/ui/NovaVendaView.fxml");
        if (controller != null) {
            controller.configurar(destinodoce.modelo.TipoPedido.ENCOMENDA);
        }
    }

    @FXML
    private void abrirClientes() {
        carregarTela("/destinodoce/ui/ClientesView.fxml");
    }

    @FXML
    private void abrirProdutos() {
        carregarTela("/destinodoce/ui/ProdutosView.fxml");
    }

    @FXML
    private void abrirPagamentos() {
        carregarTela("/destinodoce/ui/PagamentosView.fxml");
    }

    @FXML
    private void abrirRelatorios() {
        carregarTela("/destinodoce/ui/RelatoriosView.fxml");
    }

    private Object carregarTela(String caminhoFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(caminhoFxml));
            Parent tela = loader.load();
            areaConteudo.getChildren().setAll(tela);
            return loader.getController();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir a tela: " + e.getMessage()).showAndWait();
            return null;
        }
    }
}
