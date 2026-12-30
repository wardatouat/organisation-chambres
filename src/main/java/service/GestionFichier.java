package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Affectation;
import model.Groupe;
import model.Personne;

/**
 * Lire et sauvegarder les groupes dans un fichier
 */
public class GestionFichier {

    /** Début des messages d'erreur, suivi du numéro de ligne. */
    private static final String PREFIXE_ERREUR = "Ligne ";

    /**
     * Cree le gestionnaire de fichiers.
     */
    public GestionFichier() {
    }

    /**
     * Sauvegarde un groupe et son affectation actuelle dans un fichier texte
     * au format imposé par la partie 2.
     *
     * @param groupe le groupe à sauvegarder
     * @param affectation l'affectation actuelle des chambres
     * @param chemin le chemin du fichier de sauvegarde
     * @throws IOException si l'écriture du fichier échoue
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    public void sauvegarder(Groupe groupe, Affectation affectation, String chemin) throws IOException {
        if (groupe == null || affectation == null || chemin == null || chemin.isBlank()) {
            throw new IllegalArgumentException("Paramètres invalides.");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(chemin))) {
            ecrirePersonnes(writer, groupe);
            ecrireChambres(writer, groupe);
            ecrireRelations(writer, groupe);
            ecrirePreferences(writer, groupe);
            ecrireAffectations(writer, groupe, affectation);
        }
    }

    /**
     * Écrit les lignes personne(nom). dans le fichier.
     *
     * @param writer le flux d'écriture
     * @param groupe le groupe contenant les personnes
     * @throws IOException si l'écriture échoue
     */
    private void ecrirePersonnes(BufferedWriter writer, Groupe groupe) throws IOException {
        for (Personne personne : groupe.getPersonnes()) {
            writer.write("personne(" + personne.getNom() + ").");
            writer.newLine();
        }
    }

    /**
     * Écrit les lignes chambre(nom). dans le fichier.
     *
     * @param writer le flux d'écriture
     * @param groupe le groupe contenant les chambres
     * @throws IOException si l'écriture échoue
     */
    private void ecrireChambres(BufferedWriter writer, Groupe groupe) throws IOException {
        for (String chambre : groupe.getChambres()) {
            writer.write("chambre(" + chambre + ").");
            writer.newLine();
        }
    }

    /**
     * Écrit chaque relation deteste(p1,p2). une seule fois dans le fichier.
     *
     * @param writer le flux d'écriture
     * @param groupe le groupe contenant les relations
     * @throws IOException si l'écriture échoue
     */
    private void ecrireRelations(BufferedWriter writer, Groupe groupe) throws IOException {
        for (Personne personne : groupe.getPersonnes()) {
            for (Personne relation : personne.getRelations()) {
                if (personne.getNom().compareTo(relation.getNom()) < 0) {
                    writer.write("deteste(" + personne.getNom() + "," + relation.getNom() + ").");
                    writer.newLine();
                }
            }
        }
    }

    /**
     * Écrit les lignes preferences(personne,chambre1,...,chambreN). triées
     * de la chambre préférée à la moins préférée.
     *
     * @param writer le flux d'écriture
     * @param groupe le groupe contenant les personnes et leurs préférences
     * @throws IOException si l'écriture échoue
     */
    private void ecrirePreferences(BufferedWriter writer, Groupe groupe) throws IOException {
        for (Personne personne : groupe.getPersonnes()) {
            List<Map.Entry<String, Integer>> prefs = new ArrayList<>(personne.getPreferences().entrySet());
            prefs.sort(Map.Entry.comparingByValue());

            writer.write("preferences(" + personne.getNom());
            for (Map.Entry<String, Integer> entree : prefs) {
                writer.write("," + entree.getKey());
            }
            writer.write(").");
            writer.newLine();
        }
    }

    /**
     * Écrit les lignes affectation(personne,chambre). dans le fichier.
     *
     * @param writer le flux d'écriture
     * @param groupe le groupe contenant les personnes
     * @param affectation l'affectation actuelle des chambres
     * @throws IOException si l'écriture échoue
     */
    private void ecrireAffectations(BufferedWriter writer, Groupe groupe, Affectation affectation)
            throws IOException {
        for (Personne personne : groupe.getPersonnes()) {
            String chambre = affectation.getChambre(personne);
            if (chambre != null) {
                writer.write("affectation(" + personne.getNom() + "," + chambre + ").");
                writer.newLine();
            }
        }
    }

    /**
     * Lit un fichier texte décrivant un groupe et vérifie qu'il respecte le format du sujet.
     *
     * @param chemin le chemin du fichier à lire
     * @return le groupe construit à partir du fichier
     * @throws FileNotFoundException si le fichier n'existe pas
     * @throws IOException si le fichier contient une erreur (avec le numéro de ligne)
     */
    public Groupe charger(String chemin) throws IOException {
        Groupe groupe = new Groupe("Groupe");
        int numeroLigne = 0;
        int etape = 0;

        try (BufferedReader lecteur = new BufferedReader(new FileReader(chemin))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                numeroLigne++;
                // certains editeurs ajoutent un caractere invisible au debut du fichier
                if (numeroLigne == 1 && ligne.startsWith("\uFEFF")) {
                    ligne = ligne.substring(1);
                }
                ligne = ligne.trim();
                if (!ligne.isEmpty()) {
                    etape = lireLigne(groupe, ligne, numeroLigne, etape);
                }
            }
        }
        verifierGroupe(groupe, numeroLigne);
        return groupe;
    }

    /**
     * Lit une ligne du fichier et ajoute son élément au groupe.
     *
     * @param groupe le groupe en cours de construction
     * @param ligne la ligne lue, sans espaces autour
     * @param numeroLigne le numéro de la ligne
     * @param etape le rang du dernier mot-clé lu
     * @return le rang du mot-clé de cette ligne
     * @throws IOException si la ligne contient une erreur
     */
    private int lireLigne(Groupe groupe, String ligne, int numeroLigne, int etape) throws IOException {
        int position = ligne.indexOf('(');
        if (!ligne.endsWith(").") || position == -1) {
            throw erreur(numeroLigne,
                    "la ligne doit être de la forme motcle(...). avec un point final.");
        }
        String motCle = ligne.substring(0, position);
        int rang = rangMotCle(motCle);
        if (rang == -1) {
            throw erreur(numeroLigne, "mot-clé inconnu \"" + motCle
                    + "\" (attendu : personne, chambre, deteste ou preferences).");
        }
        // ordre imposé par le sujet
        if (rang < etape) {
            throw erreur(numeroLigne,
                    "ordre non respecté (d'abord les personnes, puis les chambres, puis deteste, puis preferences).");
        }
        if (rang >= 2 && etape < 2) {
            verifierAutantDeChambres(groupe, numeroLigne);
        }
        String[] arguments = ligne.substring(position + 1, ligne.length() - 2).split(",", -1);
        for (int i = 0; i < arguments.length; i++) {
            arguments[i] = arguments[i].trim();
        }
        traiterElement(groupe, rang, arguments, numeroLigne);
        return rang;
    }

    /**
     * Construit une exception dont le message commence par le numéro de ligne.
     *
     * @param numeroLigne le numéro de la ligne où se trouve l'erreur
     * @param message la description de l'erreur
     * @return l'exception à lancer
     */
    private IOException erreur(int numeroLigne, String message) {
        return new IOException(PREFIXE_ERREUR + numeroLigne + " : " + message);
    }

    /**
     * Appelle la bonne méthode de lecture selon le mot-clé de la ligne.
     *
     * @param groupe le groupe en cours de construction
     * @param rang le rang du mot-clé (0 personne, 1 chambre, 2 deteste, 3 preferences)
     * @param arguments les éléments écrits entre parenthèses
     * @param numeroLigne le numéro de la ligne lue
     * @throws IOException si la ligne contient une erreur
     */
    private void traiterElement(Groupe groupe, int rang, String[] arguments, int numeroLigne) throws IOException {
        switch (rang) {
            case 0 -> lirePersonne(groupe, arguments, numeroLigne);
            case 1 -> lireChambre(groupe, arguments, numeroLigne);
            case 2 -> lireDeteste(groupe, arguments, numeroLigne);
            default -> lirePreferences(groupe, arguments, numeroLigne);
        }
    }

    /**
     * Vérifie le nombre d'éléments écrits entre parenthèses.
     *
     * @param arguments les éléments lus
     * @param attendu le nombre d'éléments attendu
     * @param numeroLigne le numéro de la ligne lue
     * @throws IOException si le nombre d'éléments est incorrect
     */
    private void verifierNombreArguments(String[] arguments, int attendu, int numeroLigne) throws IOException {
        if (arguments.length != attendu) {
            throw erreur(numeroLigne, attendu
                    + " élément(s) attendu(s) entre parenthèses, mais " + arguments.length + " trouvé(s).");
        }
    }

    /**
     * Vérifie qu'un nom ne contient que des lettres et des chiffres.
     *
     * @param nom le nom à vérifier
     * @param numeroLigne le numéro de la ligne lue
     * @throws IOException si le nom contient d'autres caractères
     */
    private void verifierNom(String nom, int numeroLigne) throws IOException {
        if (!nom.matches("[a-zA-Z0-9]+")) {
            throw erreur(numeroLigne, "le nom \"" + nom
                    + "\" est invalide (uniquement des lettres et des chiffres).");
        }
    }

    /**
     * Lit une ligne personne(nom). et ajoute la personne au groupe.
     *
     * @param groupe le groupe en cours de construction
     * @param arguments les éléments écrits entre parenthèses
     * @param numeroLigne le numéro de la ligne lue
     * @throws IOException si la ligne est incorrecte ou si la personne existe déjà
     */
    private void lirePersonne(Groupe groupe, String[] arguments, int numeroLigne) throws IOException {
        verifierNombreArguments(arguments, 1, numeroLigne);
        String nom = arguments[0];
        verifierNom(nom, numeroLigne);
        if (groupe.trouverPersonne(nom) != null) {
            throw erreur(numeroLigne, "la personne " + nom + " est déjà définie.");
        }
        groupe.ajouterPersonne(new Personne(nom));
    }

    /**
     * Lit une ligne chambre(nom). et ajoute la chambre au groupe.
     *
     * @param groupe le groupe en cours de construction
     * @param arguments les éléments écrits entre parenthèses
     * @param numeroLigne le numéro de la ligne lue
     * @throws IOException si la ligne est incorrecte ou si la chambre existe déjà
     */
    private void lireChambre(Groupe groupe, String[] arguments, int numeroLigne) throws IOException {
        verifierNombreArguments(arguments, 1, numeroLigne);
        String nom = arguments[0];
        verifierNom(nom, numeroLigne);
        if (groupe.contientChambre(nom)) {
            throw erreur(numeroLigne, "la chambre " + nom + " est déjà définie.");
        }
        groupe.ajouterChambre(nom);
    }

    /**
     * Lit une ligne deteste(p1,p2). et ajoute la relation entre les deux personnes.
     *
     * @param groupe le groupe en cours de construction
     * @param arguments les éléments écrits entre parenthèses
     * @param numeroLigne le numéro de la ligne lue
     * @throws IOException si une personne est inconnue ou si la relation existe déjà
     */
    private void lireDeteste(Groupe groupe, String[] arguments, int numeroLigne) throws IOException {
        verifierNombreArguments(arguments, 2, numeroLigne);
        Personne p1 = trouverPersonneDefinie(groupe, arguments[0], numeroLigne);
        Personne p2 = trouverPersonneDefinie(groupe, arguments[1], numeroLigne);
        if (p1 == p2) {
            throw erreur(numeroLigne, "une personne ne peut pas se détester elle-même.");
        }
        if (p1.getRelations().contains(p2)) {
            throw erreur(numeroLigne, "la relation entre " + p1.getNom()
                    + " et " + p2.getNom() + " est déjà définie.");
        }
        groupe.ajouterRelation(p1, p2);
    }

    /**
     * Lit une ligne preferences(personne,chambre1,...,chambreN). et enregistre
     * les préférences de la personne, de la chambre préférée à la moins préférée.
     *
     * @param groupe est le groupe en construction
     * @param arguments les élements écrits entre parenthèses
     * @param numeroLigne le numéro de la ligne lue
     * @throws IOException si la ligne est incorrecte ou si une chambre est inconnue ou en double
     */
    private void lirePreferences(Groupe groupe, String[] arguments, int numeroLigne) throws IOException {
        int n = groupe.getPersonnes().size();
        verifierNombreArguments(arguments, n + 1, numeroLigne);
        Personne personne = trouverPersonneDefinie(groupe, arguments[0], numeroLigne);
        if (!personne.getPreferences().isEmpty()) {
            throw erreur(numeroLigne, "les préférences de "
                    + personne.getNom() + " sont déjà définies.");
        }

        Map<String, Integer> preferences = new HashMap<>();
        for (int i = 1; i < arguments.length; i++) {
            String chambre = arguments[i];
            if (!groupe.contientChambre(chambre)) {
                throw erreur(numeroLigne, "la chambre " + chambre + " n'est pas définie.");
            }
            if (preferences.containsKey(chambre)) {
                throw erreur(numeroLigne, "la chambre " + chambre + " apparaît deux fois.");
            }
            preferences.put(chambre, i);
        }
        personne.definirPreferences(preferences);
    }

    /**
     * Cherche si une personne est déja définie dans le groupe.
     *
     * @param groupe le groupe en cours de construction
     * @param nom le nom de la personne cherchée
     * @param numeroLigne le numéro de la ligne lue
     * @return la personne trouvée
     * @throws IOException si la personne n'a pas été définie
     */
    private Personne trouverPersonneDefinie(Groupe groupe, String nom, int numeroLigne) throws IOException {
        Personne personne = groupe.trouverPersonne(nom);
        if (personne == null) {
            throw erreur(numeroLigne, "la personne " + nom + " n'est pas définie.");
        }
        return personne;
    }

    /**
     * Vérifie, avant la première relation ou préférence, qu'il y a autant de chambres que de personnes.
     *
     * @param groupe le groupe en cours de construction
     * @param numeroLigne le numéro de la ligne lue
     * @throws IOException si les nombres sont différents
     */
    private void verifierAutantDeChambres(Groupe groupe, int numeroLigne) throws IOException {
        int nbPersonnes = groupe.getPersonnes().size();
        int nbChambres = groupe.getChambres().size();
        if (nbPersonnes != nbChambres) {
            throw erreur(numeroLigne, "le fichier définit " + nbPersonnes + " personne(s) et "
                    + nbChambres + " chambre(s) : il faut autant de chambres que de personnes.");
        }
    }

    /**
     * Vérifie, à la fin de la lecture, que le groupe est complet : au moins une personne,
     * autant de personnes que de chambres, et des préférences pour tout le monde.
     *
     * @param groupe le groupe lu
     * @param derniereLigne le numéro de la dernière ligne du fichier
     * @throws IOException si le groupe est incomplet
     */
    private void verifierGroupe(Groupe groupe, int derniereLigne) throws IOException {
        if (groupe.getPersonnes().isEmpty()) {
            throw new IOException("Le fichier ne contient aucune personne.");
        }
        verifierAutantDeChambres(groupe, derniereLigne);
        List<Personne> incompletes = groupe.verifierPreferences();
        if (!incompletes.isEmpty()) {
            throw erreur(derniereLigne, "fin du fichier, préférences manquantes pour : " + incompletes);
        }
    }

    /**
     * Donne la position d'un mot clé suivant l'ordre.
     *
     * @param motCle le mot-clé lu au début de la ligne
     * @return 0 pour personne, 1 pour chambre, 2 pour deteste, 3 pour preferences, sinon -1 
     */
    private int rangMotCle(String motCle) {
        Map<String, Integer> rangs = new HashMap<>();
        rangs.put("personne", 0);
        rangs.put("chambre", 1);
        rangs.put("deteste", 2);
        rangs.put("preferences", 3);
        return rangs.getOrDefault(motCle, -1);
    }
}
