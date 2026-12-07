package view;

import controller.EstoqueController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Perecivel;
import model.Produto;

import java.time.format.DateTimeFormatter;

/*
  Catálogo para o cliente: o que está disponível no mercado e o preço.
  Não mostra custo nem a quantidade exata em estoque.
*/
public class CatalogoView {

    @FXML private TextField txtBusca;
    @FXML private Label lblTotal;
    @FXML private TableView<Produto> tabela;
    @FXML private TableColumn<Produto, String> colProduto;
    @FXML private TableColumn<Produto, String> colCategoria;
    @FXML private TableColumn<Produto, String> colPreco;
    @FXML private TableColumn<Produto, String> colSituacao;
    @FXML private TableColumn<Produto, String> colValidade;

    private EstoqueController estoque;

    @FXML
    private void initialize() {
        UtilView.coluna(colProduto, p -> p.getNome());
        UtilView.coluna(colCategoria, p -> p.getCategoria().getNome());
        UtilView.coluna(colPreco, p -> UtilView.moeda(p.calcularPrecoVenda(1)));
        UtilView.coluna(colSituacao, p -> p.estaAbaixoDoEstoqueMinimo() ? "Últimas unidades" : "Disponível");
        UtilView.coluna(colValidade, p -> (p instanceof Perecivel perecivel && perecivel.getDataValidade() != null)
                ? perecivel.getDataValidade().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "-");
    }

    public void setEstoque(EstoqueController estoque) {
        this.estoque = estoque;
        filtrar();
    }

    @FXML
    private void filtrar() {
        String busca = txtBusca.getText() == null ? "" : txtBusca.getText().trim().toLowerCase();
        tabela.getItems().clear();
        for (Produto p : estoque.listarProdutos()) {
            boolean disponivel = p.getQuantidade() > 0;
            if (disponivel && p.getNome().toLowerCase().contains(busca)) {
                tabela.getItems().add(p);
            }
        }
        lblTotal.setText(String.valueOf(tabela.getItems().size()));
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
