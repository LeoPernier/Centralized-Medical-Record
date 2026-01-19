package io.github.leopernier.gestiondossiers;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {
    private static Scene scene;

    @Override
    public void start(Stage stage) {
        try {
            scene = new Scene(loadFXML("Dashboard"));
            stage.setScene(scene);

            // Choisir entre Full Screen ou Maximized
            // stage.setFullScreen(true);
            stage.setMaximized(true);

            stage.show();
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement du FXML principal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String name) throws IOException {
        String resource = "/io/github/leopernier/gestiondossiers/ui/" + name + ".fxml";
        FXMLLoader loader = new FXMLLoader(App.class.getResource(resource));
        return loader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
