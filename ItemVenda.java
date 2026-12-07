package model;

import java.io.Serializable;

//Classe dos produtos que serão adicionados a venda para o consumidor
//NOTA IMPORTANTE: não pode ser um reuso da classe produto porque a classe produto é um cadastro de um produto do estoque, então teria um conflito ou falta de necessidade de alguns metodos e atributos, quantidade por exemplo não precisaria da quantidade minima pois não é um estoque, é uma compra, apesar de ainda precisar de validação
public class ItemVenda implements Serializable {
    private final int codigo;
    private final String nome;
    private final double precoUnitario;
    private final int quantidade;
    private static final long serialVersionUID = 1L;

    public ItemVenda(Produto ProdutoEmTransacao, int quantidade){
        this.codigo = ProdutoEmTransacao.getCodigo();
        this.nome = ProdutoEmTransacao.getNome();
        this.precoUnitario = ProdutoEmTransacao.getPrecoUnitario();
        this.quantidade = quantidade;
    }

    public double getPrecoUnitario(){
        return this.precoUnitario;
    }
    public int getQuantidade(){
        return this.quantidade;
    }
    public int getCodigo(){
        return this.codigo;
    }
    public String getNome(){
        return this.nome;
    }
}
