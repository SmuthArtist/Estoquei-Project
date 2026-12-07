package view;

import controller.FornecedorController;
import controller.GeradorRelatorio;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import model.Fornecedor;
import model.Produto;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
  Tela da lista de compra: itens a repor, agrupados por fornecedor.
  As quantidades e os custos vêm de FornecedorController.
*/
public class ListaCompraView {

    private static final String TODOS = "Todos";

    @FXML private ComboBox<String> cbFornecedor;
    @FXML private TableView<LinhaCompra> tabela;
    @FXML private TableColumn<LinhaCompra, String> colFornecedor;
    @FXML private TableColumn<LinhaCompra, String> colProduto;
    @FXML private TableColumn<LinhaCompra, String> colQuantidade;
    @FXML private TableColumn<LinhaCompra, String> colCusto;
    @FXML private Label lblTotal;

    private FornecedorController fornecedores;
    private GeradorRelatorio gerador;
    private Map<Fornecedor, List<Produto>> grupos = Map.of();
    private boolean atualizando;

    /** Uma linha da tabela (somente exibição). */
    private record LinhaCompra(String fornecedor, String produto, int quantidade, double custo) {
    }

    @FXML
    private void initialize() {
        UtilView.coluna(colFornecedor, l -> l.fornecedor());
        UtilView.coluna(colProduto, l -> l.produto());
        UtilView.coluna(colQuantidade, l -> String.valueOf(l.quantidade()));
        UtilView.coluna(colCusto, l -> UtilView.moeda(l.custo()));
    }

    /** Recebe os controllers do back-end. Chamar logo após o load() do FXML. */
    public void setControladores(FornecedorController fornecedores, GeradorRelatorio gerador) {
        this.fornecedores = fornecedores;
        this.gerador = gerador;
        atualizar();
    }

    @FXML
    public void atualizar() {
        atualizando = true;
        try {
            grupos = fornecedores.gerarListaCompraPorFornecedor();
            String escolhido = cbFornecedor.getValue();

            List<String> nomes = new ArrayList<>();
            nomes.add(TODOS);
            for (Fornecedor f : grupos.keySet()) {
                nomes.add(f.getNome());
            }
            cbFornecedor.getItems().setAll(nomes);
            cbFornecedor.setValue(nomes.contains(escolhido) ? escolhido : TODOS);
        } catch (Exception e) {
            UtilView.erro(e);
        } finally {
            atualizando = false;
        }
        filtrar();
    }

    @FXML
    private void filtrar() {
        if (atualizando) {
            return;
        }
        String escolhido = cbFornecedor.getValue();
        List<LinhaCompra> linhas = new ArrayList<>();
        List<Produto> exibidos = new ArrayList<>();

        try {
            for (Map.Entry<Fornecedor, List<Produto>> grupo : grupos.entrySet()) {
                String nome = grupo.getKey().getNome();
                if (escolhido != null && !TODOS.equals(escolhido) && !escolhido.equals(nome)) {
                    continue;
                }
                for (Produto p : grupo.getValue()) {
                    linhas.add(new LinhaCompra(nome, p.getNome(),
                            fornecedores.calcularQuantidadeReposicao(p),
                            fornecedores.calcularCustoEstimadoProduto(p)));
                    exibidos.add(p);
                }
            }
            tabela.getItems().setAll(linhas);
            lblTotal.setText(UtilView.moeda(fornecedores.calcularCustoTotalFornecedor(exibidos)));
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    @FXML
    private void exportar() {
        if (tabela.getItems().isEmpty()) {
            UtilView.aviso("Não há itens para exportar.");
            return;
        }
        FileChooser escolha = new FileChooser();
        escolha.setTitle("Exportar lista de compra");
        escolha.setInitialFileName("lista_de_compra_" + LocalDate.now() + ".txt");
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter("Texto (*.txt)", "*.txt"));
        File destino = escolha.showSaveDialog(tabela.getScene().getWindow());
        if (destino == null) {
            return;
        }
        try {
            File salvo = gerador.salvarTxt(montarTexto(), destino);
            UtilView.info("Lista salva em:\n" + salvo.getAbsolutePath());
        } catch (IOException e) {
            UtilView.aviso("Não foi possível salvar o arquivo. Verifique a pasta e tente novamente.");
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    /** Monta o texto da lista exatamente como está na tela. */
    private String montarTexto() {
        Map<String, List<LinhaCompra>> porFornecedor = new LinkedHashMap<>();
        for (LinhaCompra l : tabela.getItems()) {
            porFornecedor.computeIfAbsent(l.fornecedor(), k -> new ArrayList<>()).add(l);
        }
        StringBuilder sb = new StringBuilder("=== LISTA DE COMPRA ===\n");
        sb.append("Data: ").append(LocalDate.now()).append("\n");
        for (Map.Entry<String, List<LinhaCompra>> grupo : porFornecedor.entrySet()) {
            sb.append("\n[").append(grupo.getKey()).append("]\n");
            for (LinhaCompra l : grupo.getValue()) {
                sb.append("- ").append(l.produto()).append(": ").append(l.quantidade())
                  .append(" un. (").append(UtilView.moeda(l.custo())).append(")\n");
            }
        }
        sb.append("\nCusto total: ").append(lblTotal.getText()).append("\n");
        return sb.toString();
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
