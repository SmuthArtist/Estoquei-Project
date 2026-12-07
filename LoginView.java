package view;

import controller.LoginController;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

public class LoginView {

    private static final double LARGURA = 1280;
    private static final double ALTURA = 800;

    private final Stage stage;
    private LoginController controller;

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public void exibir() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
            AnchorPane login = loader.load();
            controller = loader.getController();

            StackPane raiz = new StackPane(new Group(login));
            raiz.setStyle("-fx-background-color: white;");
            Scene scene = new Scene(raiz, LARGURA, ALTURA);

            var escala = Bindings.createDoubleBinding(
                () -> Math.min(scene.getWidth() / LARGURA, scene.getHeight() / ALTURA),
                scene.widthProperty(), scene.heightProperty());
            login.scaleXProperty().bind(escala);
            login.scaleYProperty().bind(escala);

            stage.setTitle("Estoquei - Login");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao carregar Login.fxml", e);
        }
    }

    public LoginController getController() {
        return controller;
    }
}