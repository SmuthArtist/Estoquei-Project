package view;

import controller.ContaController;
import controller.EstoqueController;
import controller.VendaController;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import model.ItemVenda;
import model.Produto;

/*
  Registro de vendas presenciais (gerente e funcionário).
  A venda concluída baixa o estoque e entra no histórico do cliente escolhido.
*/
public class RegistrarVendaView {

    private static final String SEM_CADASTRO = "Cliente sem cadastro";

    @FXML private ComboBox<String> cbCliente;
    @FXML private ComboBox<Produto> cbProduto;
    @FXML private TextField txtQuantidade;
    @FXML private TableView<ItemVenda> tabela;
    @FXML private TableColumn<ItemVenda, String> colProduto;
    @FXML private TableColumn<ItemVenda, String> colQuantidade;
    @FXML private TableColumn<ItemVenda, String> colPreco;
    @FXML private TableColumn<ItemVenda, String> colSubtotal;
    @FXML private Label lblTotal;

    private VendaController vendas;
    private EstoqueController estoque;

    @FXML
    private void initialize() {
        UtilView.coluna(colProduto, i -> i.getProduto().getNome());
        UtilView.coluna(colQuantidade, i -> String.valueOf(i.getQuantidade()));
        UtilView.coluna(colPreco, i -> UtilView.moeda(i.getPrecoUnitarioAplicado()));
        UtilView.coluna(colSubtotal, i -> UtilView.moeda(i.getSubtotal()));

        cbProduto.setConverter(new StringConverter<Produto>() {
            @Override
            public String toString(Produto p) {
                return p == null ? "" : p.getNome() + " (" + p.getQuantidade() + " em estoque)";
            }

            @Override
            public Produto fromString(String texto) {
                return null;
            }
        });
    }

    public void setControladores(VendaController vendas, EstoqueController estoque, ContaController contas) {
        this.vendas = vendas;
        this.estoque = estoque;
        vendas.iniciarVenda(); // começa uma venda vazia

        cbCliente.getItems().clear();
        cbCliente.getItems().add(SEM_CADASTRO);
        cbCliente.getItems().addAll(contas.listarNomesClientes());
        cbCliente.setValue(SEM_CADASTRO);
        atualizarProdutos();
        atualizarItens();
    }

    @FXML
    private void adicionarItem() {
        try {
            Produto produto = cbProduto.getValue();
            if (produto == null) {
                throw new IllegalArgumentException("Selecione o produto.");
            }
            int quantidade = Integer.parseInt(txtQuantidade.getText().trim());
            vendas.adicionarItem(produto.getCodigo(), quantidade);
            txtQuantidade.clear();
            atualizarItens();
        } catch (NumberFormatException e) {
            UtilView.aviso("Informe uma quantidade inteira válida.");
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    @FXML
    private void removerItem() {
        ItemVenda item = tabela.getSelectionModel().getSelectedItem();
        if (item == null) {
            UtilView.aviso("Selecione um item da venda para remover.");
            return;
        }
        vendas.removerItem(item.getProduto().getCodigo());
        atualizarItens();
    }

    @FXML
    private void concluir() {
        try {
            String cliente = SEM_CADASTRO.equals(cbCliente.getValue()) ? "" : cbCliente.getValue();
            vendas.setCliente(cliente);
            double total = vendas.concluirVenda("Venda no balcão");
            UtilView.info("Venda registrada! Total: " + UtilView.moeda(total));
            vendas.iniciarVenda();
            atualizarProdutos();
            atualizarItens();
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    private void atualizarProdutos() {
        cbProduto.getItems().clear();
        for (Produto p : estoque.listarProdutos()) {
            if (p.getQuantidade() > 0) {
                cbProduto.getItems().add(p);
            }
        }
    }

    private void atualizarItens() {
        tabela.getItems().clear();
        tabela.getItems().addAll(vendas.listarItensVendaAtual());
        lblTotal.setText(UtilView.moeda(vendas.calcularTotalVenda()));
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
