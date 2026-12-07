package model;

import exception.PrecoInvalidoException;
import exception.QuantidadeInvalidaException;
import java.io.Serializable;

//Classe de cadastro de um produto a ser atribuido ao estoque
//NOTA IMPORTANTE: como a classe Produto é um cadastro de um tipo de produto presente no estoque os atributos que precisem de validação como preço e quantidade não são iniciados no construtor, e para acrecimo e redução do estoque de Produtos fisicos deve ser usado o atributo quantidade, a remoção de uma classe Produto significa que o Estoque não aceita mais aquele tipo de produto, oque é diferente de aceitar e não ter(quantidade=0)
public class Produto implements Serializable {
    
    //Atributos gerados na construção
    private static final long serialVersionUID = 1L;
    private final int codigo;
    private final String nome;
    private final double custo;
    private final String fornecedor;
    private final String categoria;
    private final int estoqueMinimo;

    //Atributos que precisam de checagem
    private double precoUnitario;
    private int quantidade;
    
    
    //Construtor
    public Produto(int codigo, String nome, double custo, String fornecedor, String categoria, int estoqueMinimo){
        this.codigo = codigo;
        this.nome = nome;
        this.custo = custo;
        this.fornecedor = fornecedor;
        this.categoria = categoria;
        this.estoqueMinimo = estoqueMinimo;
        this.quantidade = 0;
    }

    //Getters
    public int getCodigo(){
        return this.codigo;
    }
    public String getNome(){
        return this.nome;
    }
    public double getCusto(){
        return this.custo;
    }
    public String getFornecedor(){
        return this.fornecedor;
    }
    public String getCategoria(){
        return this.categoria;
    }
    public int getEstoqueMinimo(){
        return this.estoqueMinimo;
    }
    public double getPrecoUnitario(){
        return this.precoUnitario;
    }
    public int getQuantidade(){
        return this.quantidade;
    }

    //Checagems
    public boolean isPrecoValido(double ofertaPreco){
        if(ofertaPreco <= custo){
            throw new PrecoInvalidoException("Preco invalido");
        }
        return true;
    }
    public boolean isQuantidadeValida(int adicao){
        if((quantidade + adicao) <= estoqueMinimo){
            throw new QuantidadeInvalidaException("Quantidade Invalida");
        }
        return true;
    }

    //Setters
    protected void setPrecoUnitario(double ofertaPreco){
        this.precoUnitario = ofertaPreco;
    }
    protected void setQuantidade(double adicao){
        this.quantidade += adicao;
    }
    
}