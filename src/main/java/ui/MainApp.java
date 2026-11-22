package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'interface graphique JavaFX pour l'organisation des chambres.
 */
public class MainApp extends Application {

    /**
     * Initialise et affiche la fenêtre principale de l'application JavaFX.
     *
     * @param stage la fenêtre principale fournie par le runtime JavaFX
     * @throws Exception si le chargement du fichier FXML ou de la feuille CSS échoue
     */
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/interface.fxml")
        );

        Scene scene = new Scene(loader.load(), 950, 600);
        scene.getStylesheets().add(
            getClass().getResource("/css/style.css").toExternalForm()
        );

        stage.setTitle("Organisation des chambres");
        stage.setScene(scene);
        stage.setMinWidth(750);
        stage.setMinHeight(500);
        stage.show();
    }

    /**
     * Lance l'application graphique JavaFX.
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        launch(args);
    }
}