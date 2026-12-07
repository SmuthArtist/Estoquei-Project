package model.preco;

import model.ItemVenda;
import model.MovimentoEstoque;
import model.Produto;
import model.Venda;

public class SugestaoPreco {

    ItemVenda produtoEmAconselhamento;
    Produto produtoNoEstoque;

    public void OfertaDemanda(Venda carrinho, MovimentoEstoque estoque){

       int contProdutosDoCarrinho = 0;
       while(contProdutosDoCarrinho < carrinho.getTamanhoCarrinho()){
            produtoEmAconselhamento = carrinho.getItemByArray(contProdutosDoCarrinho);
            produtoNoEstoque = estoque.getProdutoCadastrado(produtoEmAconselhamento.getCodigo());
            
            double oqueVendeu = produtoEmAconselhamento.getQuantidade();
            double oqueTem = produtoNoEstoque.getQuantidade();
        
            if((oqueVendeu/oqueTem) >= 0.8){
                System.out.println("O produto (" + produtoEmAconselhamento.getNome() + ") tem tido grande demanda");
            }else if((oqueVendeu/oqueTem) < 0.2){
                System.out.println("O produto (" + produtoEmAconselhamento.getNome() + ") tem tido baixa demanda");
            }
            
            contProdutosDoCarrinho++;
       }
    }
}
