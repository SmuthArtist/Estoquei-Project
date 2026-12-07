package app;
import controller.DadosDemonstracao;
import controller.ContaController;
import controller.EstoqueController;
import controller.FornecedorController;
import controller.GeradorRelatorio;
import controller.PrecoController;
import controller.VendaController;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import model.Conta;
import model.Fornecedor;
import model.PrecoNormal;
import model.Produto;
import model.Repositorio;
import model.RepositorioArquivo;
import model.Venda;
import view.Navegacao;
import view.UtilView;

import java.io.File;

/*
  Classe que roda o sistema: cria os controllers, liga um ao outro e abre a tela de login.
  Os dados ficam gravados na pasta "dados" (apague-a para voltar aos dados de exemplo).
*/
public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        try {
            Repositorio<Produto, String> produtoRepo = criarRepositorioProdutos();
            Repositorio<Venda, String> vendaRepo = criarRepositorioVendas();

            Repositorio<Conta, String> contaRepo = new RepositorioArquivo<Conta, String>(
                    "dados" + File.separator + "contas.dat", Conta::getChave);
            ContaController contas = new ContaController(contaRepo);
            contas.criarContasDeExemplo();

            boolean primeiraVez = DadosDemonstracao.semearBase(produtoRepo, vendaRepo);

            EstoqueController estoque = new EstoqueController(null, null, produtoRepo);
            VendaController vendas = new VendaController(estoque, new PrecoNormal(), vendaRepo);
            PrecoController precos = new PrecoController(estoque);
            precos.setVendaController(vendas);
            FornecedorController fornecedores = new FornecedorController(estoque);
            fornecedores.setRepositorio(new RepositorioArquivo<Fornecedor, String>(
                    "dados" + File.separator + "fornecedores.dat", Fornecedor::getCodigo));
            GeradorRelatorio relatorios = new GeradorRelatorio(produtoRepo, vendaRepo, new PrecoNormal());

            for (Produto p : estoque.listarProdutos()) {
                if (p.getFornecedor() != null) {
                    fornecedores.registrarFornecedor(p.getFornecedor());
                }
            }
            if (primeiraVez) {
                DadosDemonstracao.semearVendasDeHoje(vendas);
            }

            stage.getIcons().add(new Image(Main.class.getResourceAsStream("/view/logo.png")));
            Navegacao.iniciar(stage, contas, estoque, precos, fornecedores, relatorios, vendas);
            Navegacao.abrirLogin();
        } catch (RuntimeException e) {
            e.printStackTrace();
            UtilView.aviso("Não foi possível iniciar o sistema: " + e.getMessage()
                    + "\nSe o problema continuar, apague a pasta \"dados\" e abra de novo.");
        }
    }

    private Repositorio<Produto, String> criarRepositorioProdutos() {
        return new RepositorioArquivo<Produto, String>(
                "dados" + File.separator + "produtos.dat",
                p -> p.getCodigo().trim().toUpperCase());
    }

    private Repositorio<Venda, String> criarRepositorioVendas() {
        return new RepositorioArquivo<Venda, String>(
                "dados" + File.separator + "vendas.dat",
                Venda::getId);
    }
}
