package ui;

import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import model.Affectation;
import model.Groupe;
import model.Personne;
import service.AlgorithmeNaif;
import service.CalculJalousie;

/**
 * Menu texte de la partie 1 : l'utilisateur saisit le groupe à la main,
 * puis échange lui-même les chambres pour chercher une meilleure affectation.
 */
public class MenuManuel {

    /** Nombre maximal de personnes en mode manuel (de A à Z). */
    private static final int NB_MAX_PERSONNES = 26;

    /** Scanner utilisé pour lire les entrées clavier de l'utilisateur. */
    private final Scanner sc;
    /** Groupe de personnes et de chambres en cours de configuration. */
    private Groupe groupe;
    /** Affectation courante des chambres aux personnes du groupe. */
    private Affectation affectation;

    /**
     * Construit le menu manuel, qui lit les réponses au clavier.
     */
    public MenuManuel() {
        this.sc = new Scanner(System.in);
    }

    /**
     * Lance le déroulement complet du programme en mode manuel :
     * création des n personnes (A à Z), configuration des relations et préférences,
     * puis simulation et échanges manuels d'affectation.
     */
    public void lancer() {
        int n = 0;
        while (n < 1 || n > NB_MAX_PERSONNES) {
            try {
                System.out.print("Nombre de personnes (entre 1 et " + NB_MAX_PERSONNES + ") : ");
                n = sc.nextInt();
                if (n < 1 || n > NB_MAX_PERSONNES) {
                    System.out.println("Veuillez entrer un entier entre 1 et " + NB_MAX_PERSONNES + ".");
                }
            } catch (InputMismatchException e) {
                System.out.println("Saisie invalide : veuillez entrer un nombre entier.");
            } finally {
                sc.nextLine();
            }
        }

        this.groupe = new Groupe("Groupe");
        for (int i = 0; i < n; i++) {
            String nom = String.valueOf((char) ('A' + i));
            groupe.ajouterPersonne(new Personne(nom));
        }

        gererConfiguration();
        gererAffectation();
    }

    /**
     * Affiche les options du menu de configuration du groupe.
     */
    private void afficherMenuPrincipal() {
        System.out.println("\n--- Configuration du groupe ---");
        System.out.println("1) Ajouter une relation entre deux personnes");
        System.out.println("2) Ajouter les préférences d'une personne");
        System.out.println("3) Fin");
        System.out.print("Votre choix : ");
    }

    /**
     * Boucle de saisie des relations et des préférences du groupe.
     */
    private void gererConfiguration() {
        boolean fini = false;
        while (!fini) {
            afficherMenuPrincipal();
            int choix;
            try {
                choix = sc.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Choix incorrect : veuillez entrer 1, 2 ou 3.");
                sc.nextLine();
                continue;
            }
            sc.nextLine();

            switch (choix) {
                case 1 -> saisirRelation();
                case 2 -> saisirPreferences();
                case 3 -> fini = terminerConfiguration();
                default -> System.err.println("Choix incorrect, entrez uniquement 1, 2 ou 3.");
            }
        }
    }

    /**
     * Demande deux noms de personnes et ajoute une relation symétrique "ne s'aiment pas".
     */
    private void saisirRelation() {
        System.out.print("1re personne : ");
        String nom1 = sc.nextLine().trim().toUpperCase();
        Personne p1 = groupe.trouverPersonne(nom1);

        System.out.print("2eme personne : ");
        String nom2 = sc.nextLine().trim().toUpperCase();
        Personne p2 = groupe.trouverPersonne(nom2);

        if (p1 == null || p2 == null) {
            System.out.println("Erreur : au moins une des personnes saisies n'existe pas.");
            return;
        }

        try {
            groupe.ajouterRelation(p1, p2);
            System.out.println("Relation avec " + p1.getNom() + " et " + p2.getNom() + ".");
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }

    /**
     * Lit sur une ligne le nom d'une personne suivi de son ordre de préférence des chambres
     * séparé par des espaces (exemple : "A 1 2 3").
     */
    private void saisirPreferences() {
        int nbChambres = groupe.getNombreChambres();
        System.out.println("Entrez le nom de la personne suivi des chambres de la plus préférée à la moins préférée (ex: A 1 2 3) :");
        String ligne = sc.nextLine().trim();

        if (ligne.isEmpty()) {
            System.out.println("Erreur : saisie vide.");
            return;
        }

        String[] tokens = ligne.split("\\s+");
        Personne p = groupe.trouverPersonne(tokens[0].toUpperCase());
        if (p == null) {
            System.out.println("Erreur : la personne '" + tokens[0] + "' n'existe pas.");
            return;
        }
        if (tokens.length - 1 != nbChambres) {
            System.out.println("Erreur : vous devez indiquer exactement " + nbChambres + " chambres.");
            return;
        }

        Map<String, Integer> preferences = construirePreferences(tokens, nbChambres);
        if (preferences == null) {
            return;
        }
        try {
            p.definirPreferences(preferences);
            System.out.println("Préférences enregistrées pour " + p.getNom() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /**
     * Transforme les numéros de chambres saisis en préférences.
     *
     * @param tokens le nom de la personne suivi des numéros de chambres
     * @param nbChambres le nombre de chambres
     * @return les préférences (chambre vers rang), ou null si un numéro est invalide
     */
    private Map<String, Integer> construirePreferences(String[] tokens, int nbChambres) {
        Map<String, Integer> preferences = new HashMap<>();
        for (int i = 1; i < tokens.length; i++) {
            int numChambre;
            try {
                numChambre = Integer.parseInt(tokens[i]);
            } catch (NumberFormatException e) {
                System.out.println("Erreur : les numéros de chambres doivent être des entiers.");
                return null;
            }
            if (numChambre < 1 || numChambre > nbChambres) {
                System.out.println("Erreur : les numéros de chambres doivent être compris entre 1 et " + nbChambres + ".");
                return null;
            }
            preferences.put(String.valueOf(numChambre), i);
        }
        return preferences;
    }

    /**
     * Vérifie que chaque personne possède une liste complète de préférences avant de valider.
     *
     * @return {@code true} si toutes les préférences sont valides, {@code false} sinon
     */
    private boolean terminerConfiguration() {
        List<Personne> incompletes = groupe.verifierPreferences();
        if (!incompletes.isEmpty()) {
            System.out.println("Les préférences sont absentes ou incomplètes pour : " + incompletes);
            return false;
        }
        return true;
    }

    /**
     * Affiche l'affectation courante au format imposé ("Personne:Chambre").
     */
    private void afficherAffectation() {
        System.out.println("\nAffectation actuelle :");
        System.out.print(affectation);
    }

    /**
     * Affiche les options du menu d'échange manuel et de calcul de jalousie.
     */
    private void afficherMenuAffectation() {
        System.out.println("\n--- Gestion de l'affectation ---");
        System.out.println("1) Échanger les chambres de deux personnes");
        System.out.println("2) Afficher le nombre de personnes jalouses");
        System.out.println("3) Fin");
        System.out.print("Votre choix : ");
    }

    /**
     * Génère l'affectation initiale avec l'algorithme naïf puis permet à l'utilisateur
     * d'échanger des chambres manuellement et de consulter le coût de jalousie.
     */
    private void gererAffectation() {
        AlgorithmeNaif algo = new AlgorithmeNaif();
        this.affectation = algo.genererAffectation(groupe);

        System.out.println("\nUne première affectation automatique a été générée.");
        afficherAffectation();

        boolean fini = false;
        while (!fini) {
            afficherMenuAffectation();
            int choix;
            try {
                choix = sc.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Choix incorrect : veuillez entrer 1, 2 ou 3.");
                sc.nextLine();
                continue;
            }
            sc.nextLine();
            fini = executerChoixAffectation(choix);
        }
    }

    /**
     * Exécute un choix du menu d'affectation.
     *
     * @param choix le numéro choisi par l'utilisateur
     * @return true si l'utilisateur a choisi de terminer
     */
    private boolean executerChoixAffectation(int choix) {
        switch (choix) {
            case 1 -> {
                echangerChambres();
                afficherAffectation();
            }
            case 2 -> {
                int cout = CalculJalousie.calculerCout(affectation);
                System.out.println("Nombre de personnes jalouses : " + cout);
                afficherAffectation();
            }
            case 3 -> {
                System.out.println("Fin du programme.");
                return true;
            }
            default -> System.out.println("Choix incorrect, entrez uniquement 1, 2 ou 3.");
        }
        return false;
    }

    /**
     * Demande les noms de deux personnes existantes et échange leurs chambres attribuées.
     */
    private void echangerChambres() {
        System.out.print("1re personne : ");
        String nom1 = sc.nextLine().trim().toUpperCase();
        Personne p1 = groupe.trouverPersonne(nom1);

        System.out.print("2eme personne : ");
        String nom2 = sc.nextLine().trim().toUpperCase();
        Personne p2 = groupe.trouverPersonne(nom2);

        if (p1 == null || p2 == null) {
            System.out.println("Erreur : au moins une des personnes saisies n'existe pas.");
            return;
        }

        if (p1 == p2) {
            System.out.println("Erreur : veuillez indiquer deux personnes différentes.");
            return;
        }

        affectation.echangerChambres(p1, p2);
        System.out.println("Échange effectué entre " + p1.getNom() + " et " + p2.getNom() + ".");
    }
}
