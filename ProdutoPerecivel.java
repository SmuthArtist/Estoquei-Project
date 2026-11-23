package model;

public class ProdutoPerecivel extends Produto {

    private int diasVencimento;

    public ProdutoPerecivel(int codigo, String nome, double custo, String fornecedor, String categoria, int estoqueMinimo, int diasVencimento){
        super(codigo, nome, custo, fornecedor, categoria, estoqueMinimo);
        this.diasVencimento = diasVencimento;

    }
}
