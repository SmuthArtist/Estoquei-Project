package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class SugestaoPreco implements Serializable {

    public enum StatusSugestao {
        PENDENTE,
        APROVADA,
        REJEITADA
    }

    private final String id;
    private final Produto produto;
    private final double precoAtual;
    private final double precoSugerido;
    private final int estoqueAtual;
    private final int unidadesVendidas;
    private final String motivo;
    private final LocalDateTime criadaEm;
    private StatusSugestao status;

    public SugestaoPreco(String id,
                         Produto produto,
                         double precoAtual,
                         double precoSugerido,
                         int estoqueAtual,
                         int unidadesVendidas,
                         String motivo) {
        this.id = Objects.requireNonNull(id, "O ID da sugestão não pode ser nulo.");
        this.produto = Objects.requireNonNull(produto, "O produto não pode ser nulo.");
        if (precoAtual <= 0 || precoSugerido <= 0) {
            throw new IllegalArgumentException("O preço não pode ser negativo ou 0.");
        }
        if (estoqueAtual < 0 || unidadesVendidas < 0) {
            throw new IllegalArgumentException("Estoque e unidades vendidas não podem ser negativos.");
        }

        this.precoAtual = precoAtual;
        this.precoSugerido = precoSugerido;
        this.estoqueAtual = estoqueAtual;
        this.unidadesVendidas = unidadesVendidas;
        this.motivo = (motivo != null && !motivo.isBlank()) ? motivo.trim() : "Análise oferta x demanda";
        this.criadaEm = LocalDateTime.now();
        this.status = StatusSugestao.PENDENTE;
    }

    public String getId() {
        return id;
    }

    public Produto getProduto() {
        return produto;
    }

    public double getPrecoAtual() {
        return precoAtual;
    }

    public double getPrecoSugerido() {
        return precoSugerido;
    }

    public int getEstoqueAtual() {
        return estoqueAtual;
    }

    public int getUnidadesVendidas() {
        return unidadesVendidas;
    }

    public String getMotivo() {
        return motivo;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public StatusSugestao getStatus() {
        return status;
    }

    public void aprovar() {
        if (this.status != StatusSugestao.PENDENTE) {
            throw new IllegalStateException("Apenas sugestões PENDENTES podem ser aprovadas. Atual: " + this.status);
        }
        this.status = StatusSugestao.APROVADA;
    }

    public void rejeitar() {
        if (this.status != StatusSugestao.PENDENTE) {
            throw new IllegalStateException("Apenas sugestões PENDENTES podem ser rejeitadas. Atual: " + this.status);
        }
        this.status = StatusSugestao.REJEITADA;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Atual: R$ %.2f -> Sugerido: R$ %.2f | Estoque: %d | Vendidas: %d | %s - %s",
                id, produto.getNome(), produto.getCodigo(), precoAtual, precoSugerido,
                estoqueAtual, unidadesVendidas, status, motivo);
    }
}