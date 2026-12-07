package view;

import controller.EstoqueController;
import controller.FornecedorController;
import controller.GeradorRelatorio;
import controller.PrecoController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;

import java.util.function.Consumer;

/*
  Tela inicial: mostra os dados do usuário e o menu para as demais telas.
  Ligada ao Inicio.fxml (fx:controller="view.InicioView").
*/
public class InicioView {

    @FXML private Label lblNome;
    @FXML private Label lblCadastro;
    @FXML private Label lblSenha;
    @FXML private Label lblGastoTotal;

    private EstoqueController estoque;
    private FornecedorController fornecedores;
    private PrecoController precos;
    private GeradorRelatorio gerador;

    /** Recebe os controllers do back-end. Chamar logo após o load() do FXML. */
    public void setControladores(EstoqueController estoque,
                                 FornecedorController fornecedores,
                                 PrecoController precos,
                                 GeradorRelatorio gerador) {
        this.estoque = estoque;
        this.fornecedores = fornecedores;
        this.precos = precos;
        this.gerador = gerador;
    }

    /** Preenche os campos do usuário. Chamar logo após o load() do FXML. */
    public void setUsuario(String nome, String cadastro, String senha, double gastoTotal) {
        lblNome.setText(nome);
        lblCadastro.setText(cadastro);
        lblSenha.setText(senha); // para mascarar: "•".repeat(senha.length())
        lblGastoTotal.setText(UtilView.moeda(gastoTotal));
    }

    @FXML
    private void abrirRelatorios() {
        abrir("Relatorios.fxml", (RelatoriosView tela) -> tela.setGerador(gerador));
    }

    @FXML
    private void abrirEstoque() {
        abrir("Alertas.fxml", (AlertasView tela) -> tela.setEstoque(estoque));
    }

    @FXML
    private void abrirPrecos() {
        abrir("Precos.fxml", (PrecosView tela) -> tela.setControladores(precos, estoque));
    }

    @FXML
    private void abrirHistoricoCompras() {
        abrir("ListaCompra.fxml", (ListaCompraView tela) -> tela.setControladores(fornecedores, gerador));
    }

    /** Carrega o FXML, entrega os controllers à tela e a coloca na janela atual. */
    private <T> void abrir(String arquivo, Consumer<T> configurar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/" + arquivo));
            Parent raiz = loader.load();
            configurar.accept(loader.getController());
            lblNome.getScene().setRoot(raiz);
        } catch (Exception e) {
            UtilView.erro(e);
        }
    }
}
