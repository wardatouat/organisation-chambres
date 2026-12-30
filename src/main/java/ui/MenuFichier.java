package ui;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Scanner;

import model.Affectation;
import model.Groupe;
import service.AlgorithmeNaif;
import service.CalculJalousie;
import service.GestionFichier;
import service.OptimiseurChambres;

/**
 * Menu texte de la partie 2 : à partir d'un groupe lu dans un fichier, l'utilisateur
 * peut afficher l'affectation, lancer la résolution automatique et sauvegarder la solution.
 */
public class MenuFichier {

    /** Scanner utilisé pour lire les entrées clavier de l'utilisateur. */
    private final Scanner sc;
    /** Groupe lu dans le fichier d'entrée. */
    private final Groupe groupe;
    /** Chemin du fichier d'entrée, interdit pour la sauvegarde. */
    private final String fichierEntree;
    /** Service utilisé pour sauvegarder la solution. */
    private final GestionFichier gestionFichier;
    /** Affectation courante des chambres aux personnes du groupe. */
    private Affectation affectation;

    /**
     * Construit le menu d'un groupe déjà chargé. L'affectation de départ est la solution naïve.
     *
     * @param groupe le groupe chargé depuis le fichier texte
     * @param fichierEntree le chemin du fichier d'entrée (interdit pour la sauvegarde)
     * @throws IllegalArgumentException si le groupe est nul ou si le chemin est nul ou vide
     */
    public MenuFichier(Groupe groupe, String fichierEntree) {
        if (groupe == null || fichierEntree == null || fichierEntree.isBlank()) {
            throw new IllegalArgumentException("Groupe ou fichier d'entrée invalide.");
        }
        this.sc = new Scanner(System.in);
        this.groupe = groupe;
        this.fichierEntree = fichierEntree.trim();
        this.gestionFichier = new GestionFichier();
        this.affectation = new AlgorithmeNaif().genererAffectation(groupe);
    }

    /**
     * Affiche le menu et exécute les choix de l'utilisateur jusqu'à l'option de fin.
     */
    public void lancer() {
        boolean fini = false;
        while (!fini) {
            afficherOptions();
            int choix = lireChoixEntier();

            switch (choix) {
                case 1 -> afficherAffectation();
                case 2 -> lancerResolutionAutomatique();
                case 3 -> sauvegarderSolution();
                case 4 -> {
                    System.out.println("Fin du programme.");
                    fini = true;
                }
                default -> System.out.println("Choix incorrect, entrez uniquement 1, 2, 3 ou 4.");
            }
        }
    }

    /**
     * Option 1 : affiche l'affectation actuelle au format "Personne:Chambre", puis son coût.
     */
    private void afficherAffectation() {
        System.out.println("\nAffectation actuelle :");
        System.out.print(affectation);
        int cout = CalculJalousie.calculerCout(affectation);
        System.out.println("Coût de l'affectation (personnes jalouses) : " + cout);
    }

    /**
     * Affiche uniquement les 4 options demandées par le sujet.
     */
    private void afficherOptions() {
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
     * Option 2 : exécute l'algorithme de résolution automatique,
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
     * Option 3 : demande un nom de fichier différent du fichier d'entrée
     * et sauvegarde la solution actuelle.
     */
    private void sauvegarderSolution() {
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
