package model;

import java.io.Serializable;
import java.util.Objects;

public class Categoria implements Serializable {

    private String codigo;
    private String nome;
    private String descricao;

    public Categoria(String codigo, String nome) {
        this(codigo, nome, "");
    }

    public Categoria(String codigo, String nome, String descricao) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código da categoria não pode ser vazio.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria não pode ser vazio.");
        }
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao != null ? descricao : "";
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código da categoria não pode ser vazio.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria não pode ser vazio.");
        }
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao != null ? descricao : "";
    }

   // Em Categoria.java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Categoria categoria)) return false;
    return Objects.equals(codigo, categoria.codigo);
}

@Override
public int hashCode() {
    return Objects.hash(codigo);
}

@Override
public String toString() {
    if (descricao != null && !descricao.isBlank()) {
        return String.format("[%s] %s - %s", codigo, nome, descricao);
    }
    return String.format("[%s] %s", codigo, nome);
}
}