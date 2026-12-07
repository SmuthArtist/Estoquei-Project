package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import model.Perfil;

/*
  Tela de criação de conta (Cadastro.fxml). Só lê os campos; as regras estão em ContaController.
*/
public class CadastroView {

    @FXML private TextField campoNome;
    @FXML private PasswordField campoSenha;
    @FXML private PasswordField campoConfirmar;
    @FXML private RadioButton radioGerente;
    @FXML private RadioButton radioFuncionario;
    @FXML private RadioButton radioCliente;
    @FXML private Button botaoCriar;
    @FXML private Button botaoVoltar;

    @FXML
    private void initialize() {
        radioCliente.setSelected(true);
        botaoCriar.setOnAction(e -> criar());
        botaoVoltar.setOnAction(e -> Navegacao.abrirLogin());
    }

    private void criar() {
        try {
            Navegacao.getContas().cadastrar(campoNome.getText(), campoSenha.getText(),
                    campoConfirmar.getText(), perfilEscolhido());
            UtilView.info("Conta criada! Agora faça o login.");
            Navegacao.abrirLogin();
        } catch (IllegalArgumentException e) {
            UtilView.aviso(e.getMessage());
        }
    }

    private Perfil perfilEscolhido() {
        if (radioGerente.isSelected()) {
            return Perfil.GERENTE;
        }
        if (radioFuncionario.isSelected()) {
            return Perfil.FUNCIONARIO;
        }
        return Perfil.CLIENTE;
    }
}
