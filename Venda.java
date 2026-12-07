package model;
import exception.EstoqueInsuficienteException;
import exception.ProdutoNotFoundException;
import java.io.Serializable;
import java.util.ArrayList;

//Classe dos produtos a serem comprados pelo consumidor conforme o estoque
public class Venda implements Serializable {
    private final ArrayList<ItemVenda> Carrinho = new ArrayList<>();
    private static final long serialVersionUID = 1L;
    
    private Produto ItemCompra = null;

    //metodo que adiciona um produto do estoque ao carrinho
    public void addAoCarrinho(int codigo, MovimentoEstoque estoque, int quantidadeProdutos){
        ItemCompra = estoque.getProdutoCadastrado(codigo);
        
        if(ItemCompra == null){
            throw new ProdutoNotFoundException("Erro, produto não encontrado");
        }else if(ItemCompra.getQuantidade() < quantidadeProdutos){
            throw new EstoqueInsuficienteException("Falta produto no estoque");
        }else{
            Carrinho.add(new ItemVenda(ItemCompra, quantidadeProdutos));
            System.out.println("Foi adicionado ao carrinho o produto\nNome: " + ItemCompra.getNome() + "  Codigo:" + ItemCompra.getCodigo());
        }
    }

    public ItemVenda getItemFromCarrinho(int codigo){
        for(ItemVenda itens : Carrinho){
            if(itens.getCodigo() == codigo){
                return itens;
            }
        }
        return null;
    }

    public ItemVenda getItemByArray(int endereco){
        if(endereco >= 0 && endereco < Carrinho.size()){
            return Carrinho.get(endereco);
        }
        return null;
    }
    public int getTamanhoCarrinho(){
        return Carrinho.size();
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