import model.Produto;
import model.RecadastroException;
import model.Estoque;
import model.Venda;

public class MainTeste {
    public static void main(String args[]){
        Estoque estoque = new Estoque();
        Venda venda = new Venda();
        

        System.out.println(estoque.CadastrarProduto(1, "Ervilha", 20, "Fulano", "Planta de comer", 10, 5));
        
        try{
            System.out.println(estoque.CadastrarProduto(1, "Não Ervilha", 20, "Fulano", "Planta de comer", 10, 5));
        }catch(RecadastroException e){
            System.out.println(e.getMessage());
        }
        
        System.out.println(estoque.CadastrarProduto(2, "Concreto", 20, "Fulano", "Preda", 10, -1));
        System.out.println(estoque.AjustarPreco(1, 10));
        System.out.println(estoque.AjustarPreco(1, 30));
        System.out.println(estoque.getProdutoCadastrado(1).getPrecoUnitario());
        System.out.println(estoque.AjustarPreco(1, 50));
        System.out.println(estoque.getProdutoCadastrado(1).getPrecoUnitario());
        System.out.println(estoque.AdicionarEstoque(1, 7));
        System.out.println(estoque.AdicionarEstoque(1, 11));
        System.out.println(estoque.getProdutoCadastrado(1).getQuantidade());
        System.out.println(estoque.AdicionarEstoque(1, 1));
        System.out.println(estoque.getProdutoCadastrado(1).getQuantidade() + "\n\n\n");

        estoque.ListarProdutos();

        venda.addAoCarrinho(1, estoque, 5);
        System.out.println("A conta total ficou: R$" + venda.calcularConta());

        estoque.getHistoricoDeProduto(1).ListarHistorico();

    }
}