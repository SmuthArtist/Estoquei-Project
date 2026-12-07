package view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import model.Conta;
import model.Perfil;

/*
  Tela de login (Login.fxml). Só lê os campos; a regra está em ContaController.
*/
public class LoginView {

    @FXML private TextField campoNome;
    @FXML private PasswordField campoSenha;
    @FXML private RadioButton radioGerente;
    @FXML private RadioButton radioFuncionario;
    @FXML private RadioButton radioCliente;
    @FXML private Button botaoEntrar;
    @FXML private Button botaoCriarConta;

    @FXML
    private void initialize() {
        radioGerente.setSelected(true);
        botaoEntrar.setOnAction(e -> entrar());
        campoSenha.setOnAction(e -> entrar());
        botaoCriarConta.setOnAction(e -> Navegacao.abrirCadastro());
    }

    private void entrar() {
        try {
            String senha = campoSenha.getText();
            Conta conta = Navegacao.getContas().autenticar(campoNome.getText().trim(), senha, perfilEscolhido());
            Navegacao.entrar(conta, senha);
        } catch (IllegalArgumentException e) {
            UtilView.aviso(e.getMessage());
        }
    }

    private Perfil perfilEscolhido() {
        if (radioFuncionario.isSelected()) {
            return Perfil.FUNCIONARIO;
        }
        if (radioCliente.isSelected()) {
            return Perfil.CLIENTE;
        }
        return Perfil.GERENTE;
    }
}
