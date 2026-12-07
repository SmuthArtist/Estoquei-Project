package controller;

import model.Conta;
import model.Perfil;
import model.Repositorio;

import java.util.Optional;

/**
 * Regras de cadastro e login. As contas ficam gravadas em arquivo (dados/contas.dat).
 * Não pode haver duas contas do mesmo tipo com o mesmo nome (evita ambiguidade no login).
 */
public class ContaController {

    private final Repositorio<Conta, String> contas;

    public ContaController(Repositorio<Conta, String> contas) {
        this.contas = contas;
    }

    /**
     * Cria uma conta nova.
     *
     * @throws IllegalArgumentException se algum dado for inválido ou a conta já existir
     */
    public Conta cadastrar(String nome, String senha, String confirmacao, Perfil perfil) {
        if (nome == null || nome.trim().length() < 3) {
            throw new IllegalArgumentException("O nome precisa ter pelo menos 3 letras.");
        }
        if (senha == null || senha.length() < 4) {
            throw new IllegalArgumentException("A senha precisa ter pelo menos 4 caracteres.");
        }
        if (!senha.equals(confirmacao)) {
            throw new IllegalArgumentException("A confirmação da senha não confere.");
        }
        if (perfil == null) {
            throw new IllegalArgumentException("Escolha o tipo de usuário.");
        }
        if (contas.buscarPorId(Conta.chave(nome, perfil)).isPresent()) {
            throw new IllegalArgumentException(
                    "Já existe uma conta de " + perfil.getRotulo() + " com esse nome. Escolha outro nome.");
        }
        Conta conta = new Conta(nome, senha, perfil);
        contas.salvar(conta);
        return conta;
    }

    /**
     * Confere nome, senha e tipo de usuário.
     *
     * @throws IllegalArgumentException se faltar algum dado ou se não houver conta com esses dados
     */
    public Conta autenticar(String nome, String senha, Perfil perfil) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o seu nome.");
        }
        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Informe a senha.");
        }
        if (perfil == null) {
            throw new IllegalArgumentException("Escolha o tipo de usuário.");
        }
        Optional<Conta> conta = contas.buscarPorId(Conta.chave(nome, perfil));
        if (conta.isEmpty() || !conta.get().senhaConfere(senha)) {
            throw new IllegalArgumentException("Nome, senha ou tipo de usuário incorretos.");
        }
        return conta.get();
    }

    /** Nomes das contas de clientes (para escolher o cliente ao registrar uma venda). */
    public java.util.List<String> listarNomesClientes() {
        java.util.List<String> nomes = new java.util.ArrayList<>();
        for (Conta conta : contas.listarTodos()) {
            if (conta.getPerfil() == Perfil.CLIENTE) {
                nomes.add(conta.getNome());
            }
        }
        java.util.Collections.sort(nomes, String.CASE_INSENSITIVE_ORDER);
        return nomes;
    }

    /** Cria três contas de exemplo (senha 1234) se ainda não existir nenhuma conta. */
    public void criarContasDeExemplo() {
        if (!contas.listarTodos().isEmpty()) {
            return;
        }
        contas.salvar(new Conta("gerente", "1234", Perfil.GERENTE));
        contas.salvar(new Conta("funcionario", "1234", Perfil.FUNCIONARIO));
        contas.salvar(new Conta("cliente", "1234", Perfil.CLIENTE));
    }
}
