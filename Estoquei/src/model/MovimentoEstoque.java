package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class MovimentoEstoque implements Serializable {

    private Produto produto;
    private String tipo; // Ex: "ENTRADA" ou "SAIDA"
    private int quantidade;
    private LocalDateTime data;
    private String observacao;

    public MovimentoEstoque(Produto produto, String tipo, int quantidade, LocalDateTime data) {
        this(produto, tipo, quantidade, data, "");
    }

    public MovimentoEstoque(Produto produto,
                            String tipo,
                            int quantidade,
                            LocalDateTime data,
                            String observacao) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto da movimentação não pode ser nulo.");
        }
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("O tipo da movimentação não pode ser vazio.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade movimentada deve ser maior que zero.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data da movimentação não pode ser nula.");
        }

        this.produto = produto;
        this.tipo = tipo.trim().toUpperCase();
        this.quantidade = quantidade;
        this.data = data;
        this.observacao = observacao != null ? observacao : "";
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto da movimentação não pode ser nulo.");
        }
        this.produto = produto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("O tipo da movimentação não pode ser vazio.");
        }
        this.tipo = tipo.trim().toUpperCase();
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade movimentada deve ser maior que zero.");
        }
        this.quantidade = quantidade;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        if (data == null) {
            throw new IllegalArgumentException("A data da movimentação não pode ser nula.");
        }
        this.data = data;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao != null ? observacao : "";
    }
// Em MovimentoEstoque.java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof MovimentoEstoque that)) return false;
    return quantidade == that.quantidade
            && Objects.equals(produto, that.produto)
            && Objects.equals(tipo, that.tipo)
            && Objects.equals(data, that.data)
            && Objects.equals(observacao, that.observacao);
}

@Override
public int hashCode() {
    return Objects.hash(produto, tipo, quantidade, data, observacao);
}

@Override
public String toString() {
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    String codProd = (produto != null) ? produto.getCodigo() : "N/A";
    String nomeProd = (produto != null) ? produto.getNome() : "N/A";
    String obs = (observacao != null && !observacao.isBlank()) ? " | Obs: " + observacao : "";
    return String.format("[%s] %-7s | %s (%s) | Qtd: %d%s",
            data.format(fmt), tipo, nomeProd, codProd, quantidade, obs);
}
}