package view;

import controller.FornecedorController;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Fornecedor;

/*
  Cadastro de fornecedores (somente gerente).
*/
public class FornecedoresView {

    @FXML private TextField txtNome;
    @FXML private TextField txtCnpj;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private TableView<Fornecedor> tabela;
    @FXML private TableColumn<Fornecedor, String> colCodigo;
    @FXML private TableColumn<Fornecedor, String> colNome;
    @FXML private TableColumn<Fornecedor, String> colCnpj;
    @FXML private TableColumn<Fornecedor, String> colTelefone;
    @FXML private TableColumn<Fornecedor, String> colEmail;

    private FornecedorController fornecedores;

    @FXML
    private void initialize() {
        UtilView.coluna(colCodigo, f -> f.getCodigo());
        UtilView.coluna(colNome, f -> f.getNome());
        UtilView.coluna(colCnpj, f -> vazioSeNulo(f.getCnpj()));
        UtilView.coluna(colTelefone, f -> vazioSeNulo(f.getTelefone()));
        UtilView.coluna(colEmail, f -> vazioSeNulo(f.getEmail()));
    }

    public void setFornecedores(FornecedorController fornecedores) {
        this.fornecedores = fornecedores;
        atualizar();
    }

    @FXML
    private void adicionar() {
        try {
            fornecedores.cadastrarFornecedor(txtNome.getText(), txtCnpj.getText(),
                    txtTelefone.getText(), txtEmail.getText());
            txtNome.clear();
            txtCnpj.clear();
            txtTelefone.clear();
            txtEmail.clear();
            atualizar();
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    private void atualizar() {
        tabela.getItems().clear();
        tabela.getItems().addAll(fornecedores.listarFornecedores());
    }

    private String vazioSeNulo(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
