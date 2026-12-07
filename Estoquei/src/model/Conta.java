package model;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;

/**
 * Conta de usuário (gerente, funcionário ou cliente).
 * A senha não é gravada em texto: guardamos apenas o "resumo" (hash SHA-256) dela.
 */
public class Conta implements Serializable {

    private final String nome;
    private final String senhaHash;
    private final Perfil perfil;
    private final LocalDate dataCadastro;

    public Conta(String nome, String senha, Perfil perfil) {
        this.nome = nome.trim();
        this.senhaHash = gerarHash(senha);
        this.perfil = perfil;
        this.dataCadastro = LocalDate.now();
    }

    public String getNome() {
        return nome;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public boolean senhaConfere(String senha) {
        return senhaHash.equals(gerarHash(senha));
    }

    /** Identifica a conta: o mesmo nome pode existir em tipos diferentes, mas não duas vezes no mesmo tipo. */
    public String getChave() {
        return chave(nome, perfil);
    }

    public static String chave(String nome, Perfil perfil) {
        return perfil.name() + ":" + nome.trim().toLowerCase();
    }

    private static String gerarHash(String senha) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] bytes = sha.digest(senha.getBytes(StandardCharsets.UTF_8));
            StringBuilder texto = new StringBuilder();
            for (byte b : bytes) {
                texto.append(String.format("%02x", b));
            }
            return texto.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}
