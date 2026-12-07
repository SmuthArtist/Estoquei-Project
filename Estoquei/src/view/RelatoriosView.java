package view;

import controller.GeradorRelatorio;
import controller.ItemRelatorio;
import controller.TipoRelatorio;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/*
  Tela de relatórios (em falta, em excesso, em promoção e mais vendidos).
  A geração e a ordenação são feitas por GeradorRelatorio.
*/
public class RelatoriosView {

    private static final String[] COLUNAS = {"Código", "Produto", "Estoque", "Mínimo", "Preço", "Vendidos"};
    private static final String[] PERIODOS = {"DIARIO", "SEMANAL", "MENSAL", "ANUAL"};

    @FXML private ComboBox<TipoRelatorio> cbTipo;
    @FXML private ComboBox<String> cbPeriodo;
    @FXML private ComboBox<String> cbOrdenar;
    @FXML private TableView<ItemRelatorio> tabela;
    @FXML private TableColumn<ItemRelatorio, String> colCodigo;
    @FXML private TableColumn<ItemRelatorio, String> colProduto;
    @FXML private TableColumn<ItemRelatorio, String> colEstoque;
    @FXML private TableColumn<ItemRelatorio, String> colMinimo;
    @FXML private TableColumn<ItemRelatorio, String> colPreco;
    @FXML private TableColumn<ItemRelatorio, String> colVendidos;
    @FXML private TextArea txtRelatorio;
    @FXML private ToggleButton btnTexto;

    private GeradorRelatorio gerador;
    private List<ItemRelatorio> itensAtuais = new ArrayList<>();

    @FXML
    private void initialize() {
        cbTipo.getItems().setAll(TipoRelatorio.values());
        cbPeriodo.getItems().setAll(PERIODOS);
        cbPeriodo.setConverter(new StringConverter<String>() {
            @Override
            public String toString(String codigo) {
                return nomePeriodo(codigo);
            }

            @Override
            public String fromString(String texto) {
                return null;
            }
        });
        cbOrdenar.getItems().setAll(COLUNAS);
        cbTipo.setValue(TipoRelatorio.COMPLETO);
        cbPeriodo.setValue("MENSAL");

        UtilView.coluna(colCodigo, i -> i.codigo());
        UtilView.coluna(colProduto, i -> i.nome());
        UtilView.coluna(colEstoque, i -> String.valueOf(i.estoque()));
        UtilView.coluna(colMinimo, i -> String.valueOf(i.minimo()));
        UtilView.coluna(colPreco, i -> UtilView.moeda(i.preco()));
        UtilView.coluna(colVendidos, i -> String.valueOf(i.vendidos()));

        // Alterna entre a tabela e o texto (botões Tabela / Texto)
        tabela.visibleProperty().bind(btnTexto.selectedProperty().not());
        txtRelatorio.visibleProperty().bind(btnTexto.selectedProperty());
    }

    /* Recebe o gerador do back-end. Chamar logo após o load() do FXML. */
    public void setGerador(GeradorRelatorio gerador) {
        this.gerador = gerador;
        gerar(); // já abre com o relatório padrão preenchido
    }

    @FXML
    private void gerar() {
        TipoRelatorio tipo = cbTipo.getValue();
        String periodo = cbPeriodo.getValue();
        if (tipo == null || periodo == null) {
            UtilView.aviso("Escolha o tipo e o período do relatório.");
            return;
        }
        try {
            LocalDate hoje = LocalDate.now();
            txtRelatorio.setText(gerador.gerar(tipo, periodo, hoje));
            itensAtuais = new ArrayList<>(gerador.listarItens(tipo, periodo, hoje));
            ordenar();
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    /** Ordena a tabela usando o merge sort do controller. */
    @FXML
    private void ordenar() {
        String coluna = cbOrdenar.getValue();
        try {
            List<ItemRelatorio> lista = (coluna == null)
                    ? itensAtuais
                    : gerador.mergeSort(itensAtuais, comparadorDa(coluna));
            tabela.getItems().setAll(lista);
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    @FXML
    private void exportar() {
        String conteudo = txtRelatorio.getText();
        if (conteudo == null || conteudo.isBlank()) {
            UtilView.aviso("Gere um relatório antes de exportar.");
            return;
        }
        FileChooser escolha = new FileChooser();
        escolha.setTitle("Exportar relatório");
        escolha.setInitialFileName("relatorio_" + LocalDate.now() + ".txt");
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter("Texto (*.txt)", "*.txt"));
        File destino = escolha.showSaveDialog(tabela.getScene().getWindow());
        if (destino == null) {
            return;
        }
        try {
            File salvo = gerador.salvarTxt(conteudo, destino);
            UtilView.info("Relatório salvo em:\n" + salvo.getAbsolutePath());
        } catch (IOException e) {
            UtilView.aviso("Não foi possível salvar o arquivo. Verifique a pasta e tente novamente.");
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }

    /** Escolhe o critério de ordenação a partir do nome da coluna (Vendidos: do maior para o menor). */
    private Comparator<ItemRelatorio> comparadorDa(String coluna) {
        return switch (coluna) {
            case "Código" -> Comparator.comparing(ItemRelatorio::codigo, String.CASE_INSENSITIVE_ORDER);
            case "Produto" -> Comparator.comparing(ItemRelatorio::nome, String.CASE_INSENSITIVE_ORDER);
            case "Estoque" -> Comparator.comparingInt(ItemRelatorio::estoque);
            case "Mínimo" -> Comparator.comparingInt(ItemRelatorio::minimo);
            case "Preço" -> Comparator.comparingDouble(ItemRelatorio::preco);
            case "Vendidos" -> Comparator.comparingInt(ItemRelatorio::vendidos).reversed();
            default -> Comparator.comparing(ItemRelatorio::nome, String.CASE_INSENSITIVE_ORDER);
        };
    }

    private String nomePeriodo(String codigo) {
        if (codigo == null) {
            return "";
        }
        return switch (codigo) {
            case "DIARIO" -> "Diário";
            case "SEMANAL" -> "Semanal";
            case "MENSAL" -> "Mensal";
            case "ANUAL" -> "Anual";
            default -> codigo;
        };
    }

    /** Clicar na logo volta para a tela inicial. */
    @FXML
    private void voltarInicio() {
        Navegacao.abrirInicio();
    }
}
