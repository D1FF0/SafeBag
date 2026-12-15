package cl.diego.safebag;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Main.class.getResource("principal-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1240, 720);
        stage.setTitle("SafeBag - Gestión de Custodia de Equipaje");
        stage.setScene(scene);
        stage.show();
    }
}
