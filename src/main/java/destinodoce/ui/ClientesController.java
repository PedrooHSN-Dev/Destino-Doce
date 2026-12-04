package destinodoce.ui;

import destinodoce.modelo.Cliente;
import destinodoce.repositorio.ClienteRepositorio;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class ClientesController {

    @FXML private TextField campoPesquisa;
    @FXML private TableView<Cliente> tabela;
    @FXML private TableColumn<Cliente, String> colunaNome;
    @FXML private TableColumn<Cliente, String> colunaTelefone;
    @FXML private TableColumn<Cliente, String> colunaEndereco;

    @FXML private Label rotuloMensagem;
    @FXML private TextField campoNome;
    @FXML private TextField campoTelefone;
    @FXML private TextField campoEndereco;

    private final ClienteRepositorio repositorio = new ClienteRepositorio();
    private Cliente clienteSelecionado;

    @FXML
    public void initialize() {
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colunaEndereco.setCellValueFactory(new PropertyValueFactory<>("endereco"));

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
        List<Cliente> resultado = (termo == null || termo.isBlank())
                ? repositorio.listarTodos()
                : repositorio.pesquisarPorNome(termo.trim());
        tabela.setItems(FXCollections.observableArrayList(resultado));
    }

    @FXML
    private void novo() {
        clienteSelecionado = null;
        campoNome.clear();
        campoTelefone.clear();
        campoEndereco.clear();
        limparMensagem();
    }

    @FXML
    private void salvar() {
        try {
            String nome = obrigatorio(campoNome.getText(), "Nome");
            String telefone = campoTelefone.getText() == null ? "" : campoTelefone.getText().trim();
            String endereco = campoEndereco.getText() == null ? "" : campoEndereco.getText().trim();

            Cliente cliente;
            if (clienteSelecionado == null) {
                cliente = new Cliente(nome, telefone, endereco);
            } else {
                cliente = clienteSelecionado;
                cliente.setNome(nome);
                cliente.setTelefone(telefone);
                cliente.setEndereco(endereco);
            }

            repositorio.salvar(cliente);
            carregarTodos();
            novo();
        } catch (RuntimeException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        if (clienteSelecionado == null || clienteSelecionado.getId() == null) {
            mostrarErro("Selecione um cliente na lista para excluir.");
            return;
        }
        repositorio.excluir(clienteSelecionado.getId());
        carregarTodos();
        novo();
    }

    private void preencherFormulario(Cliente cliente) {
        clienteSelecionado = cliente;
        if (cliente == null) {
            return;
        }
        campoNome.setText(cliente.getNome());
        campoTelefone.setText(cliente.getTelefone());
        campoEndereco.setText(cliente.getEndereco());
        limparMensagem();
    }

    private String obrigatorio(String valor, String nomeDoCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(nomeDoCampo + " é obrigatório.");
        }
        return valor.trim();
    }

    private void mostrarErro(String mensagem) {
        rotuloMensagem.setText(mensagem);
    }

    private void limparMensagem() {
        rotuloMensagem.setText("");
    }
}
