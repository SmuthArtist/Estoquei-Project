package model.preco;

import model.Produto;

public class PrecoPromocional implements PoliticaDePreco {

    private final double percentualDesconto; // Ex: 0.20 para 20% de desconto

    public PrecoPromocional(double percentualDesconto) {
        if (percentualDesconto <= 0.0 || percentualDesconto >= 1.0) {
            throw new IllegalArgumentException(
                    "O percentual de desconto deve estar entre 0 (exclusivo) e 1 (exclusivo), ex: 0.20 para 20%."
            );
        }
        this.percentualDesconto = percentualDesconto;
    }

    @Override
    public double calcularPreco(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        return produto.getPrecoUnitario() * (1.0 - percentualDesconto);
    }

    public double getPercentualDesconto() {
        return percentualDesconto;
    }

    @Override
    public String getDescricao() {
        int pct = (int) Math.round(percentualDesconto * 100);
        return "Preço Promocional (" + pct + "% de desconto)";
    }
}