package ui;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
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
import service.GestionFichier;
import service.OptimiseurChambres;

/**
 * Classe Menu : interface utilisateur en mode console permettant de configurer
 * un groupe manuellement (Partie 1) ou de l'exploiter depuis un fichier texte
 * avec résolution automatique et sauvegarde (Partie 2).
 */
public class Menu {

    /** Nombre maximal de personnes en mode manuel (de A à Z). */
    private static final int NB_MAX_PERSONNES = 26;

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
     * Lance le déroulement complet du programme en mode manuel (Partie 1) :
     * création des n personnes (A à Z), configuration des relations et préférences,
     * puis simulation et échanges manuels d'affectation.
     */
    public void lancerMenu() {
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
     * Affiche les options du menu de configuration du groupe (Partie 1).
     */
    private void afficherMenuPrincipal() {
        System.out.println("\n--- Configuration du groupe ---");
        System.out.println("1) Ajouter une relation entre deux personnes");
        System.out.println("2) Ajouter les préférences d'une personne");
        System.out.println("3) Fin");
        System.out.print("Votre choix : ");
    }

    /**
     * Boucle de saisie des relations et des préférences du groupe (Partie 1).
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
        for (Personne p : groupe.getPersonnes()) {
            System.out.println(p.getNom() + ":" + affectation.getChambre(p));
        }
    }

    /**
     * Affiche les options du menu d'échange manuel et de calcul de jalousie (Partie 1).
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
     * d'échanger des chambres manuellement et de consulter le coût de jalousie (Partie 1).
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
     * Exécute un choix du menu d'affectation (Partie 1).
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

  
    /**
     * Lance le menu à 4 options de la Partie 2 après chargement et validation
     * d'un fichier de configuration de groupe.
     *
     * @param groupeCharge le groupe chargé depuis le fichier texte
     * @param fichierEntree le chemin du fichier d'entrée (interdit pour la sauvegarde)
     * @throws IllegalArgumentException si le groupe ou le chemin du fichier est nul ou vide
     */
    public void lancerMenuPartie2(Groupe groupeCharge, String fichierEntree) {
        if (groupeCharge == null || fichierEntree == null || fichierEntree.isBlank()) {
            throw new IllegalArgumentException("Groupe ou fichier d'entrée invalide.");
        }

        this.groupe = groupeCharge;
        this.affectation = new AlgorithmeNaif().genererAffectation(groupe);
        GestionFichier gestionFichier = new GestionFichier();

        boolean fini = false;
        while (!fini) {
            afficherMenuPartie2();
            int choix = lireChoixEntier();

            switch (choix) {
                case 1 -> {
                    afficherAffectation();
                    int cout = CalculJalousie.calculerCout(affectation);
                    System.out.println("Coût de l'affectation (personnes jalouses) : " + cout);
                }
                case 2 -> lancerResolutionAutomatique();
                case 3 -> sauvegarderSolutionPartie2(gestionFichier, fichierEntree.trim());
                case 4 -> {
                    System.out.println("Fin du programme.");
                    fini = true;
                }
                default -> System.out.println("Choix incorrect, entrez uniquement 1, 2, 3 ou 4.");
            }
        }
    }

    /**
     * Affiche uniquement les 4 options exigées par le sujet de la Partie 2.
     */
    private void afficherMenuPartie2() {
        System.out.println("\n--- Menu ---");
        System.out.println("1) afficher l'affectation actuelle;");
        System.out.println("2) résolution automatique;");
        System.out.println("3) sauvegarder la solution actuelle;");
        System.out.println("4) fin.");
        System.out.print("Votre choix : ");
    }

    /**
     * Lit une ligne clavier et la convertit proprement en entier sans lever d'exception
     * si l'utilisateur saisit du texte ou un nombre décimal (ex: "abc" ou "1.5").
     *
     * @return l'entier saisi, ou {@code -1} en cas de saisie invalide
     */
    private int lireChoixEntier() {
        String saisie = sc.nextLine().trim();
        try {
            return Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Option 2 (Partie 2) : exécute l'algorithme de résolution automatique,
     * garde la meilleure des deux affectations (actuelle ou proposée) et affiche son coût.
     */
    private void lancerResolutionAutomatique() {
        OptimiseurChambres optimiseur = new OptimiseurChambres();
        System.out.println("\nRecherche en cours (quelques secondes au maximum)...");
        Affectation proposee = optimiseur.optimiser(groupe, OptimiseurChambres.NB_REDEMARRAGES);
        // on garde la solution actuelle si elle est meilleure (le recuit utilise le hasard)
        if (CalculJalousie.calculerCout(proposee) < CalculJalousie.calculerCout(affectation)) {
            this.affectation = proposee;
        }

        int cout = CalculJalousie.calculerCout(affectation);
        System.out.println("Résolution automatique effectuée.");
        System.out.println("Coût de la solution proposée : " + cout);
    }

    /**
     * Option 3 (Partie 2) : demande un nom de fichier différent du fichier d'entrée
     * et sauvegarde la solution actuelle.
     *
     * @param gestionFichier le service de sauvegarde de fichiers
     * @param fichierEntree le chemin du fichier d'entrée initial
     */
    private void sauvegarderSolutionPartie2(GestionFichier gestionFichier, String fichierEntree) {
        System.out.print("Nom du fichier de sauvegarde : ");
        String fichierSortie = sc.nextLine().trim();

        if (fichierSortie.isEmpty()) {
            System.out.println("Erreur : le nom du fichier de sauvegarde ne peut pas être vide.");
            return;
        }

        if (sontMemesFichiers(fichierEntree, fichierSortie)) {
            System.out.println("Erreur : le fichier de sauvegarde doit être différent du fichier d'entrée.");
            return;
        }

        try {
            gestionFichier.sauvegarder(groupe, affectation, fichierSortie);
            System.out.println("Solution sauvegardée dans : " + fichierSortie);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    /**
     * Vérifie si deux chemins désignent le même fichier sur le système de fichiers.
     *
     * @param chemin1 le premier chemin
     * @param chemin2 le second chemin
     * @return {@code true} s'ils pointent vers le même fichier, {@code false} sinon
     */
    private boolean sontMemesFichiers(String chemin1, String chemin2) {
        try {
            Path p1 = Path.of(chemin1).toAbsolutePath().normalize();
            Path p2 = Path.of(chemin2).toAbsolutePath().normalize();
            return p1.equals(p2);
        } catch (InvalidPathException e) {
            return chemin1.equals(chemin2);
        }
    }
}