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
 * Classe Menu: Interface utilisateur en mode console permettant de configurer un groupe,
 * de simuler une affectation de chambres et de calculer son coût de jalousie.
 */
public class Menu {

    /** Scanner utilisé pour lire les entrées clavier de l'utilisateur. */
    private final Scanner sc;
    /** Groupe de personnes et de chambres en cours de configuration. */
    private Groupe groupe;
    /** Affectation courante des chambres aux personnes du groupe. */
    private Affectation affectation;

    /**
     * Construit un nouveau menu interactif sur l'entrée standard.
     */
    public Menu() {
        this.sc = new Scanner(System.in);
    }

    /**
     * Lance le déroulement complet du programme en mode console :
     * création des n personnes (A à Z), configuration des relations et préférences,
     * puis simulation et échanges manuels d'affectation.
     */
    public void lancerMenu() {
        int n = 0;
        while (n < 1 || n > 26) {
            try {
                System.out.print("Nombre de personnes (entre 1 et 26) : ");
                n = sc.nextInt();
                if (n < 1 || n > 26) {
                    System.out.println("Veuillez entrer un entier entre 1 et 26.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Saisie invalide : veuillez entrer un nombre entier.");
            } finally {
                sc.nextLine(); // Vide le tampon dans tous les cas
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
     * Utiliser pour la boucle de saisie des relations et des preferences du groupe.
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
            sc.nextLine(); // Vide le tampon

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
        String nomPersonne = tokens[0].toUpperCase();
        Personne p = groupe.trouverPersonne(nomPersonne);

        if (p == null) {
            System.out.println("Erreur : la personne '" + tokens[0] + "' n'existe pas.");
            return;
        }

        if (tokens.length - 1 != nbChambres) {
            System.out.println("Erreur : vous devez indiquer exactement " + nbChambres + " chambres.");
            return;
        }

        Map<Integer, Integer> preferences = new HashMap<>();
        try {
            for (int i = 1; i < tokens.length; i++) {
                int chambre = Integer.parseInt(tokens[i]);
                preferences.put(chambre, i);
            }
            p.definirPreferences(preferences);
            System.out.println("Préférences enregistrées pour " + p.getNom() + ".");
        } catch (NumberFormatException e) {
            System.out.println("Erreur : les numéros de chambres doivent être des entiers.");
        } catch (IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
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
        for (Personne p : groupe.getPersonnes()) {
            System.out.println(p.getNom() + ":" + affectation.getChambre(p));
        }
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
            sc.nextLine(); // Vide le tampon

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
                    fini = true;
                }
                default -> System.out.println("Choix incorrect, entrez uniquement 1, 2 ou 3.");
            }
        }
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