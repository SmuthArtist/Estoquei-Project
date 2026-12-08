package model;


import java.io.Serializable;

public interface PoliticaDePreco extends Serializable {

    
    double calcularPreco(Produto produto, int quantidade);
    
    String getDescricao();
}