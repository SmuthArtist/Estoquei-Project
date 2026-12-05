package model;
import java.util.ArrayList;

//Classe dos produtos a serem comprados pelo consumidor conforme o estoque
public class Venda {
    private ArrayList<ItemVenda> Carrinho = new ArrayList<>();
    
    private Produto ItemCompra = null;

    //meotdo que adiciona um produto do estoque ao carrinho
    //NOTA IMPORTANTE: o acrecimo ao carrinho funciona, porem ele não checa a quantidade do estoque, então ele pode pegar mais do que tem, corrigir depois
    public void addAoCarrinho(int codigo, Estoque estoque, int quantidadeProdutos){
        ItemCompra = estoque.getProdutoCadastrado(codigo);
        
        if(ItemCompra == null){
            throw new ProdutoNotFoundException("Erro, produto não encontrado");
        }else{
            Carrinho.add(new ItemVenda(ItemCompra, quantidadeProdutos));
            System.out.println("Foi adicionado ao carrinho o produto\nNome: " + ItemCompra.getNome() + "  Codigo:" + ItemCompra.getCodigo());
        }
    }

    //Metodo que calcula a conta do carrinho total
    //NOTA IMPORTANTE, a variavel ContaTotal esta de placeholder, a depender de como for o desenrolar do codigo talvez seja com ser um atributo da classe e atualizar a cada acrecimo ou remoção de produto e deixar esse metodo somente como um getter
    public double calcularConta(){
        double ContaTotal = 0;
        for(ItemVenda compras : Carrinho){
            ContaTotal += compras.getQuantidade() * compras.getPrecoUnitario();
        }
        return ContaTotal;
    }


}