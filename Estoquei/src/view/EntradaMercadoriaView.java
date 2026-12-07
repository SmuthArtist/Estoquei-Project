package view;

import controller.EstoqueController;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import model.Produto;

/*
  Entrada de mercadoria: registra o que chegou dos fornecedores e aumenta o estoque.
*/
public class EntradaMercadoriaView {

    @FXML private ComboBox<Produto> cbProduto;
    @FXML private TextField txtQuantidade;
    @FXML private TextField txtObservacao;
    @FXML private TableView<Produto> tabela;
    @FXML private TableColumn<Produto, String> colCodigo;
    @FXML private TableColumn<Produto, String> colProduto;
    @FXML private TableColumn<Produto, String> colFornecedor;
    @FXML private TableColumn<Produto, String> colEstoque;
    @FXML private TableColumn<Produto, String> colMinimo;

    private EstoqueController estoque;

    @FXML
    private void initialize() {
        UtilView.coluna(colCodigo, p -> p.getCodigo());
        UtilView.coluna(colProduto, p -> p.getNome());
        UtilView.coluna(colFornecedor, p -> p.getFornecedor() == null ? "-" : p.getFornecedor().getNome());
        UtilView.coluna(colEstoque, p -> String.valueOf(p.getQuantidade()));
        UtilView.coluna(colMinimo, p -> String.valueOf(p.getEstoqueMinimo()));

        cbProduto.setConverter(new StringConverter<Produto>() {
            @Override
            public String toString(Produto p) {
                return p == null ? "" : p.getCodigo() + " - " + p.getNome();
            }

            @Override
            public Produto fromString(String texto) {
                return null;
            }
        });
    }

    public void setEstoque(EstoqueController estoque) {
        this.estoque = estoque;
        atualizar();
    }

    @FXML
    private void registrar() {
        try {
            Produto produto = cbProduto.getValue();
            if (produto == null) {
                throw new IllegalArgumentException("Selecione o produto.");
            }
            int quantidade = Integer.parseInt(txtQuantidade.getText().trim());
            String observacao = txtObservacao.getText().isBlank() ? "Entrada de mercadoria" : txtObservacao.getText().trim();
            estoque.registrarEntrada(produto.getCodigo(), quantidade, observacao);
            UtilView.info("Entrada registrada! Estoque de " + produto.getNome() + ": " + produto.getQuantidade());
            txtQuantidade.clear();
            txtObservacao.clear();
            atualizar();
        } catch (NumberFormatException e) {
            UtilView.aviso("Informe uma quantidade inteira válida.");
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    private void atualizar() {
        tabela.getItems().clear();
        tabela.getItems().addAll(estoque.listarProdutos());
        cbProduto.getItems().clear();
        cbProduto.getItems().addAll(estoque.listarProdutos());
        tabela.refresh();
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
