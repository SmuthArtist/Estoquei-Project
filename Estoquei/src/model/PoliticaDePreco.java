package model;


import java.io.Serializable;

public interface PoliticaDePreco extends Serializable {

    /**
     * Calcula o preço unitário aplicado para um produto de acordo com a quantidade solicitada.
     */
    double calcularPreco(Produto produto, int quantidade);

    /**
     * Retorna uma descrição legível da política de preço para exibição em menus/relatórios.
     */
    String getDescricao();
}