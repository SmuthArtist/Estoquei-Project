import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import repository.Repositorio;
import repository.RepositorioArquivo;
import model.Produto;
import model.Venda;
import model.preco.PoliticaDePreco;
import model.preco.SugestaoPreco;
import controller.EstoqueController;
import controller.FornecedorController;
import controller.PrecoController;
import controller.VendaController;
import view.LoginView;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stagePrimary) throws Exception {
        Repositorio<Produto, String> produtoRepo = new RepositorioArquivo<>("produtos.dat");
        Repositorio<Venda, String> vendaRepo = new RepositorioArquivo<>("vendas.dat");

        PoliticaDePreco politicaPadrao = new SugestaoPreco();

        EstoqueController estoqueController = new EstoqueController(null, null, produtoRepo);
        FornecedorController fornecedorController = new FornecedorController(estoqueController);
        PrecoController precoController = new PrecoController(estoqueController, politicaPadrao);
        VendaController vendaController = new VendaController(estoqueController, politicaPadrao, vendaRepo);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
        Parent root = loader.load();

        LoginView loginView = loader.getController();
        if (loginView != null) {
            loginView.setControllers(estoqueController, fornecedorController, precoController, vendaController);
        }

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/view/estilo.css").toExternalForm());

        stagePrimary.setTitle("Estoquei - Login");
        stagePrimary.setScene(scene);
        stagePrimary.show();
    }
}