package view;

import controller.VendaController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.ItemVenda;
import model.Venda;

import java.util.List;

/*
  Histórico de compras.
  - Gerente e funcionário veem todas as compras feitas no mercado.
  - Cliente vê somente as compras dele.
*/
public class HistoricoComprasView {

    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;
    @FXML private Label lblQuantidade;
    @FXML private Label lblTotal;
    @FXML private TableView<Venda> tabela;
    @FXML private TableColumn<Venda, String> colData;
    @FXML private TableColumn<Venda, String> colCliente;
    @FXML private TableColumn<Venda, String> colItens;
    @FXML private TableColumn<Venda, String> colTotal;

    private VendaController vendas;
    private String nomeCliente; // null = todas as compras do mercado

    @FXML
    private void initialize() {
        UtilView.coluna(colData, v -> UtilView.dataHora(v.getData()));
        UtilView.coluna(colCliente, v -> v.getCliente().isBlank() ? "-" : v.getCliente());
        UtilView.coluna(colItens, v -> resumirItens(v));
        UtilView.coluna(colTotal, v -> UtilView.moeda(v.getTotal()));
    }

    /** nomeCliente = null mostra todas as compras do mercado; com um nome, só as desse cliente. */
    public void setDados(VendaController vendas, String nomeCliente) {
        this.vendas = vendas;
        this.nomeCliente = nomeCliente;
        if (nomeCliente != null) {
            lblTitulo.setText("Minhas compras");
            lblSubtitulo.setText("Compras feitas por " + nomeCliente);
            tabela.getColumns().remove(colCliente);
        }
        atualizar();
    }

    @FXML
    public void atualizar() {
        List<Venda> lista = (nomeCliente == null)
                ? vendas.listarVendasRegistradas()
                : vendas.listarVendasDoCliente(nomeCliente);
        tabela.getItems().clear();
        // mais recentes primeiro
        for (int i = lista.size() - 1; i >= 0; i--) {
            tabela.getItems().add(lista.get(i));
        }
        double total = 0;
        for (Venda v : lista) {
            total += v.getTotal();
        }
        lblQuantidade.setText(String.valueOf(lista.size()));
        lblTotal.setText(UtilView.moeda(total));
    }

    private String resumirItens(Venda venda) {
        StringBuilder texto = new StringBuilder();
        for (ItemVenda item : venda.getItens()) {
            if (texto.length() > 0) {
                texto.append(", ");
            }
            texto.append(item.getQuantidade()).append("x ").append(item.getProduto().getNome());
        }
        return texto.toString();
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
