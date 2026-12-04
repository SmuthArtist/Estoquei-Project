package model;

public class ProdutoPerecivel extends Produto {

    private static final long serialVersionUID = 1L;
    private final int diasVencimento;

    public ProdutoPerecivel(int codigo, String nome, double custo, String fornecedor, String categoria, int estoqueMinimo, int diasVencimento){
        super(codigo, nome, custo, fornecedor, categoria, estoqueMinimo);
        this.diasVencimento = diasVencimento;

    }

    public int getDiasVencimento() {
        return this.diasVencimento;
    }
}
