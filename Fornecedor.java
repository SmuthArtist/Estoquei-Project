package model;

import java.util.Objects;

public class Fornecedor {

    private String codigo;
    private String nome;
    private String cnpj;
    private String telefone;
    private String email;

    public Fornecedor(String codigo, String nome, String cnpj, String telefone, String email) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código do fornecedor não pode ser vazio.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do fornecedor não pode ser vazio.");
        }
        this.codigo = codigo;
        this.nome = nome;
        this.cnpj = cnpj;
        this.telefone = telefone;
        this.email = email;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código do fornecedor não pode ser vazio.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do fornecedor não pode ser vazio.");
        }
        this.nome = nome;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Em Fornecedor.java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Fornecedor that)) return false;
    return Objects.equals(codigo, that.codigo);
}

@Override
public int hashCode() {
    return Objects.hash(codigo);
}

@Override
public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("[").append(codigo).append("] ").append(nome);
    if (cnpj != null && !cnpj.isBlank()) {
        sb.append(" | CNPJ: ").append(cnpj);
    }
    if (telefone != null && !telefone.isBlank()) {
        sb.append(" | Tel: ").append(telefone);
    }
    return sb.toString();
}
}