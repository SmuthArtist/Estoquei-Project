package model;

public class ItemVenda {
    private int codigo;
    private String nome;
    private double precoUnitario;
    private int quantidade;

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
}
