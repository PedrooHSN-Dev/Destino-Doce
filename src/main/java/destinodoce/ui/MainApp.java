package destinodoce.ui;

import destinodoce.util.CatalogoInicial;
import destinodoce.util.JpaUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage palcoPrincipal) throws IOException {
        JpaUtil.iniciar();
        CatalogoInicial.popularSeVazio();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/destinodoce/ui/MainView.fxml"));
        Parent raiz = loader.load();

        palcoPrincipal.setTitle("Destino Doce - Vendas e Encomendas");
        palcoPrincipal.setScene(new Scene(raiz, 1000, 650));
        palcoPrincipal.setMinWidth(800);
        palcoPrincipal.setMinHeight(500);
        palcoPrincipal.show();
    }

    @Override
    public void stop() {

        JpaUtil.encerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
