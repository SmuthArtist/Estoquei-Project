package view;

import controller.EstoqueController;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import model.Produto;

import java.util.function.Function;

public class AlertasView {

    @FXML private Label lblTotal;
    @FXML private TableView<Produto> tabela;
    @FXML private TableColumn<Produto, String> colCodigo;
    @FXML private TableColumn<Produto, String> colProduto;
    @FXML private TableColumn<Produto, String> colEstoque;
    @FXML private TableColumn<Produto, String> colMinimo;
    @FXML private TableColumn<Produto, String> colSituacao;

    private EstoqueController estoque;

    /* Chamado pelo JavaFX depois de carregar o FXML. */
    @FXML
    private void initialize() {
        configurar(colCodigo, p -> String.valueOf(p.getCodigo()));
        configurar(colProduto, p -> p.getNome());
        configurar(colEstoque, p -> String.valueOf(p.getQuantidade()));
        configurar(colMinimo, p -> String.valueOf(p.getEstoqueMinimo()));
        configurar(colSituacao, p -> p.getQuantidade() == 0 ? "Em falta" : "Abaixo do mínimo");

        tabela.setRowFactory(t -> new TableRow<Produto>() {
            @Override
            protected void updateItem(Produto p, boolean vazio) {
                super.updateItem(p, vazio);
                getStyleClass().removeAll("linha-falta", "linha-baixo");
                if (!vazio && p != null) {
                    getStyleClass().add(p.getQuantidade() == 0 ? "linha-falta" : "linha-baixo");
                }
            }
        });
    }

    /* Recebe o controller do back-end. Chamar logo após o load(). */
    public void setEstoque(EstoqueController estoque) {
        this.estoque = estoque;
        atualizar();
    }

    @FXML
    public void atualizar() {
        tabela.getItems().setAll(estoque.listarProdutosAbaixoEstoqueMinimo());
        tabela.refresh();
        lblTotal.setText(String.valueOf(getTotalAlertas()));
    }

    public int getTotalAlertas() {
        return tabela.getItems().size();
    }

    private void configurar(TableColumn<Produto, String> coluna, Function<Produto, String> valor) {
        coluna.setCellValueFactory(d -> new SimpleStringProperty(valor.apply(d.getValue())));
        coluna.setSortable(false);
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
