package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import model.Perfil;

/*
  Tela inicial: mostra os dados do usuário e o menu para as demais telas.
  Ligada ao Inicio.fxml (fx:controller="view.InicioView").
*/
public class InicioView {

    @FXML private Label lblNome;
    @FXML private Label lblCadastro;
    @FXML private Label lblSenha;
    @FXML private Label lblGastoTotal;
    @FXML private Button btnProdutos;     // só existem na tela de gerente/funcionário
    @FXML private Button btnFornecedores;

    /** Preenche os campos do usuário. Chamar logo após o load() do FXML. */
    public void setUsuario(String nome, String cadastro, String senha, double gastoTotal) {
        lblNome.setText(nome);
        lblCadastro.setText(cadastro);
        lblSenha.setText(senha); // para mascarar: "•".repeat(senha.length())
        lblGastoTotal.setText(UtilView.moeda(gastoTotal));
    }

    /** Esconde o que o perfil não pode usar (cadastro de produtos é só do gerente). */
    public void setPerfil(Perfil perfil) {
        boolean gerente = (perfil == Perfil.GERENTE);
        for (Button botao : new Button[]{btnProdutos, btnFornecedores}) {
            if (botao != null) {
                botao.setVisible(gerente);
                botao.setManaged(gerente);
            }
        }
    }

    @FXML
    private void abrirRelatorios() {
        Navegacao.abrirRelatorios();
    }

    @FXML
    private void abrirEstoque() {
        Navegacao.abrirAlertas();
    }

    @FXML
    private void abrirPrecos() {
        Navegacao.abrirPrecos();
    }

    @FXML
    private void abrirListaCompra() {
        Navegacao.abrirListaCompra();
    }

    @FXML
    private void abrirProdutos() {
        Navegacao.abrirProdutos();
    }

    @FXML
    private void abrirRegistrarVenda() {
        Navegacao.abrirRegistrarVenda();
    }

    @FXML
    private void abrirEntrada() {
        Navegacao.abrirEntradaMercadoria();
    }

    @FXML
    private void abrirFornecedores() {
        Navegacao.abrirFornecedores();
    }

    @FXML
    private void abrirCatalogo() {
        Navegacao.abrirCatalogo();
    }

    @FXML
    private void abrirHistoricoCompras() {
        Navegacao.abrirHistoricoCompras();
    }

    @FXML
    private void sair() {
        Navegacao.abrirLogin();
    }
}
