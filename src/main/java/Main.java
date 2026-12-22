import java.io.FileNotFoundException;
import java.io.IOException;

import model.Groupe;
import service.GestionFichier;
import ui.Menu;

/**
 * Lance le programme.
 */
public class Main {

    /**
     * Point d'entree.
     *
     * @param args chemin du fichier (optionnel)
     */
    public static void main(String[] args) {
        Menu menu = new Menu();

        if (args.length == 0) {
            menu.lancerMenu();
        } else {
            GestionFichier fichier = new GestionFichier();
            try {
                Groupe groupe = fichier.charger(args[0]);
                menu.lancerMenuPartie2(groupe, args[0]);
            } catch (FileNotFoundException e) {
                System.out.println("Erreur : le fichier " + args[0] + " n'existe pas.");
            } catch (IOException e) {
                System.out.println("Erreur dans le fichier : " + e.getMessage());
            }
        }
    }
}