package model.preco;

import model.Produto;

public class PrecoPorQuantidade implements PoliticaDePreco {

    private static final int QUANTIDADE_MINIMA_DESCONTO = 6;
    private static final double PERCENTUAL_DESCONTO = 0.10; // 10%

    @Override
    public double calcularPreco(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }

        double precoBase = produto.getPrecoUnitario();
        if (quantidade >= QUANTIDADE_MINIMA_DESCONTO) {
            return precoBase * (1.0 - PERCENTUAL_DESCONTO);
        }
        return precoBase;
    }

    @Override
    public String getDescricao() {
        return "Preço por Quantidade (10% de desconto a partir de 6 unidades)";
    }
}