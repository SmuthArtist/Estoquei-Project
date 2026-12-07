package model;
import exception.PrecoInvalidoException;
import exception.ProdutoNotFoundException;
import exception.QuantidadeInvalidaException;
import exception.RecadastroException;
import java.io.Serializable;
import java.util.ArrayList;
import model.preco.HistoricoPreco;

//Classe que gerencia o cadastro de produtos presentes no Estoque
public class MovimentoEstoque implements Serializable {
    private static final long serialVersionUID = 1L;
    private final ArrayList<Produto> ProdutosCadastrados = new ArrayList<>();
    private final ArrayList<HistoricoPreco> HistoricoProdutos = new ArrayList<>();

    public void ListarProdutos(){
        for(Produto itens : ProdutosCadastrados){
            System.out.println("Nome: " + itens.getNome() + "  Quantidade:" + itens.getQuantidade() + "  Preco:" + itens.getPrecoUnitario() + "  Codigo:" + itens.getCodigo());
        }
    }

    public Produto getProdutoCadastrado(int codigo){
        for(Produto itens : ProdutosCadastrados){
            if(itens.getCodigo() == codigo){
                return itens;
            }
        }
        return null;
    }

    public HistoricoPreco getHistoricoDeProduto(int codigo){
        for(HistoricoPreco itens : HistoricoProdutos){
            if(itens.getId() == codigo){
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
        //Esse tranbolho embaixo é feio, mas funciona. Ele pega o ultimo item adicionado no ArrayList ProdutosCadastrados e tendo a referencia dele por ser o ultimo(Tamanho do array-1) ele puxa o nome e o codigo, e sempre vai ser o ultimo porque chama na hora do cadastro
        HistoricoProdutos.add(new HistoricoPreco(ProdutosCadastrados.get(ProdutosCadastrados.size()-1).getCodigo(), ProdutosCadastrados.get(ProdutosCadastrados.size()-1).getNome()));
        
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
                getHistoricoDeProduto(ItemEmAjuste.getCodigo()).registrarNoHistorico(ajuste);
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