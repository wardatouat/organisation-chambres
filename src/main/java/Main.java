import ui.Menu;

/**
 * Point d'entrée principal de l'application en mode console.
 */
public class Main {

    /**
     * Démarre l'interface textuelle de gestion et d'affectation des chambres.
     *
     * @param args arguments de la ligne de commande (non utilisés en partie 1)
     */
    public static void main(String[] args) {
        Menu menu = new Menu();
        menu.lancerMenu();
    }
}