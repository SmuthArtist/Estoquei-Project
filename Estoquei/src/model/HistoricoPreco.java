package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class HistoricoPreco implements Serializable {

    private Produto produto;
    private double precoAntigo;
    private double precoNovo;
    private LocalDateTime data;

    public HistoricoPreco(Produto produto, double precoAntigo, double precoNovo, LocalDateTime data) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto do histórico de preço não pode ser nulo.");
        }
        if (precoAntigo < 0 || precoNovo < 0) {
            throw new IllegalArgumentException("Os preços não podem ser negativos.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data da alteração de preço não pode ser nula.");
        }

        this.produto = produto;
        this.precoAntigo = precoAntigo;
        this.precoNovo = precoNovo;
        this.data = data;
    }

    public double getVariacaoPercentual() {
        if (precoAntigo == 0) {
            return precoNovo > 0 ? 100.0 : 0.0;
        }
        return ((precoNovo - precoAntigo) / precoAntigo) * 100.0;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto do histórico de preço não pode ser nulo.");
        }
        this.produto = produto;
    }

    public double getPrecoAntigo() {
        return precoAntigo;
    }

    public void setPrecoAntigo(double precoAntigo) {
        if (precoAntigo < 0) {
            throw new IllegalArgumentException("O preço antigo não pode ser negativo.");
        }
        this.precoAntigo = precoAntigo;
    }

    public double getPrecoNovo() {
        return precoNovo;
    }

    public void setPrecoNovo(double precoNovo) {
        if (precoNovo < 0) {
            throw new IllegalArgumentException("O preço novo não pode ser negativo.");
        }
        this.precoNovo = precoNovo;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        if (data == null) {
            throw new IllegalArgumentException("A data da alteração de preço não pode ser nula.");
        }
        this.data = data;
    }
// Em HistoricoPreco.java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof HistoricoPreco that)) return false;
    return Double.compare(precoAntigo, that.precoAntigo) == 0
            && Double.compare(precoNovo, that.precoNovo) == 0
            && Objects.equals(produto, that.produto)
            && Objects.equals(data, that.data);
}

@Override
public int hashCode() {
    return Objects.hash(produto, precoAntigo, precoNovo, data);
}

@Override
public String toString() {
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    String codProd = (produto != null) ? produto.getCodigo() : "N/A";
    double variacao = getVariacaoPercentual();
    String sinal = variacao > 0 ? "+" : "";
    return String.format("[%s] Produto %s: R$ %.2f -> R$ %.2f (%s%.1f%%)",
            data.format(fmt), codProd, precoAntigo, precoNovo, sinal, variacao);
}
}