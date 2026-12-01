package model;
import java.util.ArrayList;

public class Estoque {
    ArrayList<Produto> ProdutosCadastrados = new ArrayList<>();

    public Produto getProdutoCadastrado(int codigo){
        for(Produto itens : ProdutosCadastrados){
            if(itens.getCodigo() == codigo){
                return itens;
            }
        }
        return null;
    }

    public boolean CadastrarProduto(int codigo, String nome, double custo, String fornecedor, String categoria, int estoqueMinimo, int diasVencimento) throws RecadastroException{
        
        if(this.getProdutoCadastrado(codigo) != null){
            throw new RecadastroException("Item ja cadastrado");
        }

        if(diasVencimento > 0){
            ProdutosCadastrados.add(new ProdutoPerecivel(codigo, nome, custo, fornecedor, categoria, estoqueMinimo, diasVencimento));
        }else{
            ProdutosCadastrados.add(new Produto(codigo, nome, custo, fornecedor, categoria, estoqueMinimo));
        }
        return true;
    }

    public boolean AjustarPreco(int codigo, double ajuste){

        Produto ItemEmAjuste = this.getProdutoCadastrado(codigo);
        
        if(ItemEmAjuste == null){
            throw new ProdutoNotFoundException("Erro, produto não encontrado");
        }

        try{
            if(ItemEmAjuste.isPrecoValido(ajuste) == true){
                ItemEmAjuste.setPrecoUnitario(ajuste);
                return true;
            }
        }catch(PrecoInvalidoException e){
            System.out.println("Erro, preco invalido");
        }
        return false;
    }

    public boolean AdicionarEstoque(int codigo, int adicao){

        Produto ItemEmAjuste = this.getProdutoCadastrado(codigo);
        
        if(ItemEmAjuste == null){
            throw new ProdutoNotFoundException("Erro, produto não encontrado");
        }

        try{
            if(ItemEmAjuste.isQuantidadeValida(adicao) == true){
                ItemEmAjuste.setQuantidade(adicao);
                return true;
            }            
        }catch(QuantidadeInvalidaException e){
            System.out.println("Erro, quantidade invalida");
        } 
        return false;
    }


}