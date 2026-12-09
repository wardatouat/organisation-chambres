import java.io.IOException;

import model.Groupe;
import service.GestionFichier;
import ui.Menu;

/**
 * Point d'entrée principal de l'application en mode console (Partie 1 et Partie 2).
 */
public class Main {

    /**
     * Lance le mode manuel de la Partie 1 si aucun argument n'est fourni,
     * ou charge le fichier passé en argument et lance le menu de la Partie 2.
     *
     * @param args arguments de la ligne de commande (args[0] = chemin du fichier groupe)
     */
    public static void main(String[] args) {
        Menu menu = new Menu();

        if (args.length == 0) {
            menu.lancerMenu();
            return;
        }

        String cheminFichier = args[0];
        GestionFichier gestionFichier = new GestionFichier();

        try {
            Groupe groupe = gestionFichier.charger(cheminFichier);
            menu.lancerMenuPartie2(groupe, cheminFichier);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Erreur lors du chargement du fichier : " + e.getMessage());
        }
    }
}