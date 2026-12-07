package model.preco;

import model.Produto;

public class PrecoNormal implements PoliticaDePreco {

    @Override
    public double calcularPreco(Produto produto, int quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        return produto.getPrecoUnitario();
    }

    @Override
    public String getDescricao() {
        return "Preço Normal";
    }
}