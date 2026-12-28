import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.NoSuchElementException;

import model.Groupe;
import service.GestionFichier;
import ui.Menu;

/**
 * Lance le programme.
 */
public class Main {

    /**
     * Constructeur prive : la classe sert seulement a lancer le programme.
     */
    private Main() {
    }

    /**
     * Point d'entree.
     *
     * @param args chemin du fichier (optionnel)
     */
    public static void main(String[] args) {
        if (args.length > 1) {
            System.out.println("Erreur : un seul fichier attendu (mettez le chemin entre guillemets s'il contient des espaces).");
            return;
        }
        Menu menu = new Menu();
        try {
            if (args.length == 0) {
                menu.lancerMenu();
            } else {
                GestionFichier fichier = new GestionFichier();
                Groupe groupe = fichier.charger(args[0]);
                menu.lancerMenuPartie2(groupe, args[0]);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Erreur : le fichier " + args[0] + " n'existe pas.");
        } catch (IOException e) {
            System.out.println("Erreur dans le fichier : " + e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("\nSaisie interrompue, fin du programme.");
        }
    }
}