import model.Produto;
import model.RecadastroException;
import model.AconselhadorPreco;
import model.Estoque;
import model.Venda;

public class MainTeste2 {
    public static void main(String args[]){
        Estoque estoque = new Estoque();
        Venda venda = new Venda();
        AconselhadorPreco politica = new AconselhadorPreco();

        estoque.CadastrarProduto(1, "Ervilha", 20, "Fulano", "Planta de comer", 10, 5);
        estoque.AdicionarEstoque(1, 100);
        estoque.CadastrarProduto(2, "Brocolis", 20, "Fulano", "Planta de comer", 10, 5);
        estoque.AdicionarEstoque(2, 100);

        char placeholder = 97;
        int placeholderQuantidade = 100;
        for(int i=3; i<=10; i++){
            estoque.CadastrarProduto(i, Character.toString(placeholder), 20, "Fulano", "Planta de comer", 10, 5);
            estoque.AdicionarEstoque(i, 100);
            venda.addAoCarrinho(i, estoque, placeholderQuantidade);
            placeholder++;
            placeholderQuantidade -= 12;
        }

        venda.addAoCarrinho(1, estoque, 5);
        venda.addAoCarrinho(2, estoque, 80);

        
        politica.OfertaDemanda(venda, estoque);
        

    }
}