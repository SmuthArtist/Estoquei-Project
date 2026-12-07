package model;

import java.io.Serializable;
import java.util.Objects;

public class ItemVenda implements Serializable {

    private Produto produto;
    private int quantidade;
    private double precoUnitarioAplicado;

    public ItemVenda(Produto produto, int quantidade, double precoUnitarioAplicado) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto do item de venda não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade do item deve ser maior que zero.");
        }
        if (precoUnitarioAplicado < 0) {
            throw new IllegalArgumentException("O preço unitário aplicado não pode ser negativo.");
        }

        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitarioAplicado = precoUnitarioAplicado;
    }

    /**
     * Calcula o subtotal do item: quantidade * preço unitário aplicado,
     * arredondado para duas casas decimais.
     */
    public double getSubtotal() {
        return Math.round((this.quantidade * this.precoUnitarioAplicado) * 100.0) / 100.0;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto do item de venda não pode ser nulo.");
        }
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade do item deve ser maior que zero.");
        }
        this.quantidade = quantidade;
    }

    public double getPrecoUnitarioAplicado() {
        return precoUnitarioAplicado;
    }

    public void setPrecoUnitarioAplicado(double precoUnitarioAplicado) {
        if (precoUnitarioAplicado < 0) {
            throw new IllegalArgumentException("O preço unitário aplicado não pode ser negativo.");
        }
        this.precoUnitarioAplicado = precoUnitarioAplicado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemVenda itemVenda)) return false;
        return quantidade == itemVenda.quantidade
                && Double.compare(precoUnitarioAplicado, itemVenda.precoUnitarioAplicado) == 0
                && Objects.equals(produto, itemVenda.produto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(produto, quantidade, precoUnitarioAplicado);
    }

    @Override
    public String toString() {
        String nomeProd = (produto != null) ? produto.getNome() : "Produto sem nome";
        String codProd = (produto != null) ? produto.getCodigo() : "N/A";
        return String.format("[%s] %s | Qtd: %d | Unit.: R$ %.2f | Subtotal: R$ %.2f",
                codProd, nomeProd, quantidade, precoUnitarioAplicado, getSubtotal());
    }
}
