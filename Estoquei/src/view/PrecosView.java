package view;

import controller.EstoqueController;
import controller.PrecoController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import model.HistoricoPreco;
import model.Produto;
import model.SugestaoPreco;

import java.util.Objects;

/*
  Tela de preços: sugestões do sistema, histórico e alteração manual.
  Só exibe e captura dados.
*/
public class PrecosView {

    @FXML private TextField txtDias;
    @FXML private TableView<SugestaoPreco> tabelaSugestoes;
    @FXML private TableColumn<SugestaoPreco, String> colProduto;
    @FXML private TableColumn<SugestaoPreco, String> colMotivo;
    @FXML private TableColumn<SugestaoPreco, String> colPrecoAtual;
    @FXML private TableColumn<SugestaoPreco, String> colPrecoSugerido;
    @FXML private ComboBox<Produto> cbProduto;
    @FXML private TableView<HistoricoPreco> tabelaHistorico;
    @FXML private TableColumn<HistoricoPreco, String> colData;
    @FXML private TableColumn<HistoricoPreco, String> colPrecoAnterior;
    @FXML private TableColumn<HistoricoPreco, String> colPrecoNovo;
    @FXML private TextField txtNovoPreco;
    @FXML private Button btnRejeitar;
    @FXML private Button btnAprovar;
    @FXML private Button btnAlterar;

    private PrecoController precos;

    @FXML
    private void initialize() {
        if (txtDias.getText() == null || txtDias.getText().isBlank()) {
            txtDias.setText("30");
        }
        UtilView.coluna(colProduto, s -> rotulo(s.getProduto()));
        UtilView.coluna(colMotivo, s -> s.getMotivo());
        UtilView.coluna(colPrecoAtual, s -> UtilView.moeda(s.getPrecoAtual()));
        UtilView.coluna(colPrecoSugerido, s -> UtilView.moeda(s.getPrecoSugerido()));

        UtilView.coluna(colData, h -> UtilView.dataHora(h.getData()));
        UtilView.coluna(colPrecoAnterior, h -> UtilView.moeda(h.getPrecoAntigo()));
        UtilView.coluna(colPrecoNovo, h -> UtilView.moeda(h.getPrecoNovo()));

        cbProduto.setConverter(new StringConverter<Produto>() {
            @Override
            public String toString(Produto p) {
                return rotulo(p);
            }

            @Override
            public Produto fromString(String texto) {
                return null;
            }
        });
    }

    /** Recebe os controllers do back-end. Chamar logo após o load() do FXML. */
    /** Funcionário só consulta: não pode aprovar/rejeitar sugestões nem alterar preços. */
    public void setSomenteLeitura(boolean somenteLeitura) {
        btnRejeitar.setDisable(somenteLeitura);
        btnAprovar.setDisable(somenteLeitura);
        btnAlterar.setDisable(somenteLeitura);
        txtNovoPreco.setDisable(somenteLeitura);
    }

    public void setControladores(PrecoController precos, EstoqueController estoque) {
        this.precos = precos;
        cbProduto.getItems().setAll(estoque.listarProdutos());
    }

    @FXML
    private void gerarSugestoes() {
        int dias;
        try {
            dias = Integer.parseInt(txtDias.getText().trim());
        } catch (NumberFormatException e) {
            UtilView.aviso("Informe o número de dias com um número inteiro (ex.: 30).");
            return;
        }
        try {
            tabelaSugestoes.getItems().setAll(precos.gerarSugestoes(dias));
            if (tabelaSugestoes.getItems().isEmpty()) {
                UtilView.info("Nenhuma sugestão de preço para este período.");
            }
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    @FXML
    private void aprovar() {
        SugestaoPreco sugestao = tabelaSugestoes.getSelectionModel().getSelectedItem();
        if (sugestao == null) {
            UtilView.aviso("Selecione uma sugestão para aprovar.");
            return;
        }
        try {
            precos.aprovarSugestao(sugestao.getId());
            tabelaSugestoes.getItems().remove(sugestao);
            carregarHistorico();
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    @FXML
    private void rejeitar() {
        SugestaoPreco sugestao = tabelaSugestoes.getSelectionModel().getSelectedItem();
        if (sugestao == null) {
            UtilView.aviso("Selecione uma sugestão para rejeitar.");
            return;
        }
        try {
            precos.rejeitarSugestao(sugestao.getId());
            tabelaSugestoes.getItems().remove(sugestao);
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    @FXML
    private void carregarHistorico() {
        Produto produto = cbProduto.getValue();
        if (produto == null) {
            tabelaHistorico.getItems().clear();
            return;
        }
        String codigo = String.valueOf(produto.getCodigo());
        tabelaHistorico.getItems().setAll(
                precos.listarHistoricoPrecos().stream()
                        .filter(h -> h.getProduto() != null
                                && Objects.equals(String.valueOf(h.getProduto().getCodigo()), codigo))
                        .toList());
    }

    @FXML
    private void alterarPreco() {
        Produto produto = cbProduto.getValue();
        if (produto == null) {
            UtilView.aviso("Selecione um produto.");
            return;
        }
        double valor;
        try {
            valor = Double.parseDouble(txtNovoPreco.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            UtilView.aviso("Digite o preço como número (ex.: 12,50).");
            return;
        }
        try {
            precos.alterarPreco(String.valueOf(produto.getCodigo()), valor);
            txtNovoPreco.clear();
            carregarHistorico();
            UtilView.info("Preço alterado.");
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    private String rotulo(Produto p) {
        return p == null ? "" : p.getCodigo() + " - " + p.getNome();
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
