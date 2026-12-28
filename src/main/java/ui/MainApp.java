package ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'interface graphique JavaFX permettant de lancer
 * la fenêtre principale de l'application d'organisation des chambres.
 */
public class MainApp extends Application {

    /**
     * Cree l'application graphique.
     */
    public MainApp() {
    }

    /**
     * Initialise et affiche la fenêtre principale en chargeant la vue FXML
     * et la feuille de style CSS associée.
     *
     * @param stage la fenêtre principale fournie par JavaFX
     * @throws Exception si le chargement du fichier FXML ou CSS échoue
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
     * Lance l'application JavaFX.
     *
     * @param args les arguments passés en ligne de commande
     */
    public static void main(String[] args) {
        launch(args);
    }
}