package view;

import controller.EstoqueController;
import controller.FornecedorController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import model.Fornecedor;
import model.Perecivel;
import model.Produto;

import java.util.ArrayList;
import java.util.List;

/*
  Cadastro, edição e exclusão de produtos (somente gerente).
  A tela lê os campos e entrega ao EstoqueController, que valida e grava.
  Preço e quantidade não são editados aqui: o preço muda na tela de Preços
  e a quantidade muda com as entradas de mercadoria e as vendas.
*/
public class ProdutosView {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNome;
    @FXML private TextField txtPreco;
    @FXML private TextField txtCusto;
    @FXML private TextField txtQuantidade;
    @FXML private TextField txtMinimo;
    @FXML private ComboBox<Fornecedor> cbFornecedor;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private DatePicker dpValidade;
    @FXML private Button btnAdicionar;
    @FXML private Button btnSalvar;
    @FXML private Button btnExcluir;
    @FXML private Label lblModo;
    @FXML private TableView<Produto> tabela;
    @FXML private TableColumn<Produto, String> colCodigo;
    @FXML private TableColumn<Produto, String> colProduto;
    @FXML private TableColumn<Produto, String> colTipo;
    @FXML private TableColumn<Produto, String> colPreco;
    @FXML private TableColumn<Produto, String> colEstoque;

    private EstoqueController estoque;

    @FXML
    private void initialize() {
        UtilView.coluna(colCodigo, p -> p.getCodigo());
        UtilView.coluna(colProduto, p -> p.getNome());
        UtilView.coluna(colTipo, p -> p.getTipoProduto());
        UtilView.coluna(colPreco, p -> UtilView.moeda(p.getPrecoUnitario()));
        UtilView.coluna(colEstoque, p -> String.valueOf(p.getQuantidade()));

        cbFornecedor.setConverter(new StringConverter<Fornecedor>() {
            @Override
            public String toString(Fornecedor f) {
                return f == null ? "" : f.getNome();
            }

            @Override
            public Fornecedor fromString(String texto) {
                return null;
            }
        });

        // Clicar numa linha carrega o produto no formulário para editar
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                carregarNoFormulario(novo);
            }
        });
        modoCadastro();
    }

    public void setControladores(EstoqueController estoque, FornecedorController fornecedores) {
        this.estoque = estoque;
        cbFornecedor.getItems().clear();
        cbFornecedor.getItems().addAll(fornecedores.listarFornecedores());
        atualizarListas();
    }

    @FXML
    private void adicionar() {
        try {
            estoque.cadastrarProduto(
                    txtCodigo.getText(),
                    txtNome.getText(),
                    numero(txtPreco, "preço de venda"),
                    numero(txtCusto, "custo"),
                    inteiro(txtQuantidade, "quantidade"),
                    inteiro(txtMinimo, "estoque mínimo"),
                    cbFornecedor.getValue(),
                    cbCategoria.getEditor().getText(),
                    dpValidade.getValue());
            UtilView.info("Produto cadastrado!");
            novo();
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    @FXML
    private void salvar() {
        Produto selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UtilView.aviso("Selecione um produto da lista para salvar as alterações.");
            return;
        }
        try {
            estoque.atualizarProduto(
                    selecionado.getCodigo(),
                    txtNome.getText(),
                    numero(txtCusto, "custo"),
                    inteiro(txtMinimo, "estoque mínimo"),
                    cbFornecedor.getValue(),
                    cbCategoria.getEditor().getText(),
                    dpValidade.getValue());
            UtilView.info("Produto atualizado!");
            novo();
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    @FXML
    private void excluir() {
        Produto selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            UtilView.aviso("Selecione um produto da lista para excluir.");
            return;
        }
        if (!UtilView.confirmar("Excluir \"" + selecionado.getNome() + "\"? As vendas já feitas continuam no histórico.")) {
            return;
        }
        try {
            estoque.removerProduto(selecionado.getCodigo());
            novo();
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    /** Limpa o formulário e volta ao modo "cadastrar produto novo". */
    @FXML
    private void novo() {
        tabela.getSelectionModel().clearSelection();
        txtCodigo.clear();
        txtNome.clear();
        txtPreco.clear();
        txtCusto.clear();
        txtQuantidade.clear();
        txtMinimo.clear();
        cbFornecedor.setValue(null);
        cbCategoria.getEditor().clear();
        dpValidade.setValue(null);
        modoCadastro();
        atualizarListas();
    }

    private void carregarNoFormulario(Produto p) {
        txtCodigo.setText(p.getCodigo());
        txtNome.setText(p.getNome());
        txtPreco.setText(String.format("%.2f", p.getPrecoUnitario()).replace('.', ','));
        txtCusto.setText(String.format("%.2f", p.getCusto()).replace('.', ','));
        txtQuantidade.setText(String.valueOf(p.getQuantidade()));
        txtMinimo.setText(String.valueOf(p.getEstoqueMinimo()));
        cbFornecedor.setValue(p.getFornecedor());
        cbCategoria.getEditor().setText(p.getCategoria().getNome());
        boolean perecivel = p instanceof Perecivel;
        dpValidade.setValue(perecivel ? ((Perecivel) p).getDataValidade() : null);

        // Na edição: código, preço e quantidade ficam travados; validade só para perecíveis
        txtCodigo.setDisable(true);
        txtPreco.setDisable(true);
        txtQuantidade.setDisable(true);
        dpValidade.setDisable(!perecivel);
        btnAdicionar.setDisable(true);
        btnSalvar.setDisable(false);
        btnExcluir.setDisable(false);
        lblModo.setText("Editando " + p.getCodigo() + ". Preço: tela Preços. Quantidade: entrada de mercadoria.");
    }

    private void modoCadastro() {
        txtCodigo.setDisable(false);
        txtPreco.setDisable(false);
        txtQuantidade.setDisable(false);
        dpValidade.setDisable(false);
        btnAdicionar.setDisable(false);
        btnSalvar.setDisable(true);
        btnExcluir.setDisable(true);
        lblModo.setText("Selecione um produto da lista para editar ou excluir.");
    }

    private double numero(TextField campo, String nome) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um valor válido para " + nome + ".");
        }
    }

    private int inteiro(TextField campo, String nome) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um número inteiro válido para " + nome + ".");
        }
    }

    private void atualizarListas() {
        List<Produto> produtos = estoque.listarProdutos();
        tabela.getItems().clear();
        tabela.getItems().addAll(produtos);

        List<String> categorias = new ArrayList<>();
        for (Produto p : produtos) {
            String nome = p.getCategoria().getNome();
            if (!categorias.contains(nome)) {
                categorias.add(nome);
            }
        }
        cbCategoria.getItems().clear();
        cbCategoria.getItems().addAll(categorias);
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
