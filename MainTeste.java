import model.Produto;
import model.Estoque;

public class MainTeste {
    public static void main(String args[]){
        Estoque estoque = new Estoque();

        System.out.println(estoque.CadastrarProduto(1, "Ervilha", 20, "Fulano", "Planta de comer", 10, 5));
        System.out.println(estoque.CadastrarProduto(1, "Não Ervilha", 20, "Fulano", "Planta de comer", 10, 5));
        System.out.println(estoque.CadastrarProduto(2, "Concreto", 20, "Fulano", "Preda", 10, -1));
        System.out.println(estoque.AjustarPreco(1, 10));
        System.out.println(estoque.AjustarPreco(1, 30));
        System.out.println(estoque.getProdutoCadastrado(1).getPrecoUnitario());
        System.out.println(estoque.AdicionarEstoque(1, 7));
        System.out.println(estoque.AdicionarEstoque(1, 11));
        System.out.println(estoque.getProdutoCadastrado(1).getQuantidade());
        System.out.println(estoque.AdicionarEstoque(1, 1));
        System.out.println(estoque.getProdutoCadastrado(1).getQuantidade());

    }
}