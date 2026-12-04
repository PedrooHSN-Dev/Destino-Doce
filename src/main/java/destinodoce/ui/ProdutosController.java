package destinodoce.ui;

import destinodoce.modelo.CategoriaProduto;
import destinodoce.modelo.Produto;
import destinodoce.repositorio.ProdutoRepositorio;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.util.List;

public class ProdutosController {

    @FXML private TextField campoPesquisa;
    @FXML private TableView<Produto> tabela;
    @FXML private TableColumn<Produto, String> colunaNome;
    @FXML private TableColumn<Produto, String> colunaCategoria;
    @FXML private TableColumn<Produto, String> colunaSabor;
    @FXML private TableColumn<Produto, String> colunaPreco;
    @FXML private TableColumn<Produto, String> colunaAtivo;

    @FXML private Label rotuloMensagem;
    @FXML private TextField campoNome;
    @FXML private ComboBox<CategoriaProduto> campoCategoria;
    @FXML private TextField campoSabor;
    @FXML private TextField campoPreco;
    @FXML private CheckBox campoAtivo;

    private final ProdutoRepositorio repositorio = new ProdutoRepositorio();
    private Produto produtoSelecionado;

    @FXML
    public void initialize() {
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaSabor.setCellValueFactory(new PropertyValueFactory<>("sabor"));
        colunaCategoria.setCellValueFactory(dados ->
                new javafx.beans.property.SimpleStringProperty(dados.getValue().getCategoria().toString()));
        colunaPreco.setCellValueFactory(dados ->
                new javafx.beans.property.SimpleStringProperty(Formatadores.moeda(dados.getValue().getPreco())));
        colunaAtivo.setCellValueFactory(dados ->
                new javafx.beans.property.SimpleStringProperty(dados.getValue().isAtivo() ? "Sim" : "Não"));

        campoCategoria.setItems(FXCollections.observableArrayList(CategoriaProduto.values()));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> preencherFormulario(novo));

        carregarTodos();
    }

    @FXML
    private void carregarTodos() {
        tabela.setItems(FXCollections.observableArrayList(repositorio.listarTodos()));
        limparMensagem();
    }

    @FXML
    private void pesquisar() {
        String termo = campoPesquisa.getText();
        List<Produto> resultado = (termo == null || termo.isBlank())
                ? repositorio.listarTodos()
                : repositorio.pesquisar(termo.trim());
        tabela.setItems(FXCollections.observableArrayList(resultado));
    }

    @FXML
    private void novo() {
        produtoSelecionado = null;
        campoNome.clear();
        campoSabor.clear();
        campoPreco.clear();
        campoCategoria.getSelectionModel().clearSelection();
        campoAtivo.setSelected(true);
        limparMensagem();
    }

    @FXML
    private void salvar() {
        try {
            String nome = obrigatorio(campoNome.getText(), "Nome");
            String sabor = obrigatorio(campoSabor.getText(), "Sabor");
            CategoriaProduto categoria = campoCategoria.getValue();
            if (categoria == null) {
                throw new IllegalArgumentException("Selecione a categoria.");
            }
            BigDecimal preco = lerPreco(campoPreco.getText());

            Produto produto;
            if (produtoSelecionado == null) {
                produto = new Produto(nome, categoria, sabor, preco);
            } else {
                produto = produtoSelecionado;
                produto.setNome(nome);
                produto.setCategoria(categoria);
                produto.setSabor(sabor);
                produto.setPreco(preco);
            }
            produto.setAtivo(campoAtivo.isSelected());

            repositorio.salvar(produto);
            carregarTodos();
            novo();
        } catch (RuntimeException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        if (produtoSelecionado == null || produtoSelecionado.getId() == null) {
            mostrarErro("Selecione um produto na lista para excluir.");
            return;
        }
        repositorio.excluir(produtoSelecionado.getId());
        carregarTodos();
        novo();
    }

    private void preencherFormulario(Produto produto) {
        produtoSelecionado = produto;
        if (produto == null) {
            return;
        }
        campoNome.setText(produto.getNome());
        campoSabor.setText(produto.getSabor());
        campoCategoria.setValue(produto.getCategoria());
        campoPreco.setText(produto.getPreco().toPlainString());
        campoAtivo.setSelected(produto.isAtivo());
        limparMensagem();
    }

    private String obrigatorio(String valor, String nomeDoCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(nomeDoCampo + " é obrigatório.");
        }
        return valor.trim();
    }

    private BigDecimal lerPreco(String texto) {
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(",", "."));
            if (valor.signum() < 0) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Informe um preço válido (ex.: 4,00).");
        }
    }

    private void mostrarErro(String mensagem) {
        rotuloMensagem.setText(mensagem);
    }

    private void limparMensagem() {
        rotuloMensagem.setText("");
    }
}
