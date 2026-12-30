package ui;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import model.Affectation;
import model.Groupe;
import model.Personne;
import service.CalculJalousie;
import service.GestionFichier;
import service.OptimiseurChambres;

/**
 * Contrôleur principal de l'interface graphique JavaFX pour l'organisation des chambres.
 */
public class MainController {

    /** Nombre maximal de personnes dans un groupe créé à la main (de A à Z). */
    private static final int NB_MAX_PERSONNES = 26;

    /** Écran de configuration du groupe. */
    @FXML private VBox ecranConfiguration;
    /** Écran de gestion des relations de jalousie. */
    @FXML private VBox ecranRelations;
    /** Écran de saisie des préférences de chambres. */
    @FXML private VBox ecranPreferences;
    /** Écran de génération de l'affectation. */
    @FXML private VBox ecranAffectation;
    /** Écran d'affichage du résultat et d'échange manuel. */
    @FXML private VBox ecranResultat;

    /** Champ de saisie du nombre de personnes. */
    @FXML private TextField nombrePersonnes;
    /** Liste visuelle des personnes du groupe. */
    @FXML private ListView<String> listePersonnes;
    /** Label de retour utilisateur sur l'écran de configuration. */
    @FXML private Label messageConfiguration;

    /** Sélecteur de la première personne pour une relation. */
    @FXML private ComboBox<Personne> personne1;
    /** Sélecteur de la deuxième personne pour une relation. */
    @FXML private ComboBox<Personne> personne2;
    /** Liste visuelle des relations enregistrées. */
    @FXML private ListView<String> listeRelations;
    /** Label de retour utilisateur sur l'écran des relations. */
    @FXML private Label messageRelations;

    /** Sélecteur de la personne dont on définit les préférences. */
    @FXML private ComboBox<Personne> personnePreferences;
    /** Champ de saisie de l'ordre des chambres préférées. */
    @FXML private TextField ordrePreferences;
    /** Label de retour utilisateur sur l'écran des préférences. */
    @FXML private Label messagePreferences;

    /** Label de retour utilisateur sur l'écran d'affectation. */
    @FXML private Label messageAffectation;

    /** Liste affichant la répartition courante des chambres. */
    @FXML private ListView<String> listeResultat;
    /** Sélecteur de la première personne pour un échange de chambre. */
    @FXML private ComboBox<Personne> echangePersonne1;
    /** Sélecteur de la deuxième personne pour un échange de chambre. */
    @FXML private ComboBox<Personne> echangePersonne2;
    /** Label affichant le coût de jalousie et les retours d'échange. */
    @FXML private Label messageResultat;

    /** Groupe courant manipulé par l'application. */
    private Groupe groupe;
    /** Affectation courante des chambres. */
    private Affectation affectationCourante;

    /** Fichier d'où vient le groupe actuel (null si le groupe a été créé à la main). */
    private File fichierCharge;
    /** Service de lecture et sauvegarde de fichiers. */
    private final GestionFichier gestionFichier = new GestionFichier();
    /** Algorithme d'optimisation des affectations. */
    private final OptimiseurChambres optimiseur = new OptimiseurChambres();

    /**
     * Cree le controleur de l'interface graphique.
     */
    public MainController() {
    }

    /**
     * Affiche l'écran demandé et masque les autres écrans du StackPane.
     *
     * @param ecran le conteneur VBox à afficher
     */
    private void afficherEcran(VBox ecran) {
        VBox[] ecrans = {
            ecranConfiguration,
            ecranRelations,
            ecranPreferences,
            ecranAffectation,
            ecranResultat
        };

        for (VBox v : ecrans) {
            v.setVisible(false);
            v.setManaged(false);
        }

        ecran.setVisible(true);
        ecran.setManaged(true);
    }

    /** Affiche l'écran de configuration. */
    @FXML
    private void showConfiguration() {
        afficherEcran(ecranConfiguration);
    }

    /** Affiche l'écran des relations. */
    @FXML
    private void showRelations() {
        afficherEcran(ecranRelations);
    }

    /** Affiche l'écran des préférences. */
    @FXML
    private void showPreferences() {
        afficherEcran(ecranPreferences);
    }

    /** Affiche l'écran d'affectation. */
    @FXML
    private void showAffectation() {
        afficherEcran(ecranAffectation);
    }

    /** Affiche l'écran de résultat. */
    @FXML
    private void showResult() {
        afficherEcran(ecranResultat);
    }

    /**
     * Crée un nouveau groupe de n personnes nommées de A à Z.
     */
    @FXML
    private void creerGroupe() {
        try {
            int nombre = Integer.parseInt(nombrePersonnes.getText().trim());
            if (nombre < 1 || nombre > NB_MAX_PERSONNES) {
                throw new IllegalArgumentException(
                    "Le nombre doit être compris entre 1 et " + NB_MAX_PERSONNES + "."
                );
            }
            initialiserGroupe(nombre);
            messageConfiguration.setText(
                nombre + " personnes ont été créées (A à " + (char) ('A' + nombre - 1) + ")."
            );
        } catch (NumberFormatException e) {
            messageConfiguration.setText("Veuillez saisir un nombre entier valide.");
        } catch (IllegalArgumentException e) {
            messageConfiguration.setText(e.getMessage());
        }
    }

    /**
     * Remplace le groupe actuel par un groupe de n personnes nommées A, B, C...
     *
     * @param nombre le nombre de personnes
     */
    private void initialiserGroupe(int nombre) {
        groupe = new Groupe("Groupe");
        fichierCharge = null;
        affectationCourante = null;
        for (int i = 0; i < nombre; i++) {
            groupe.ajouterPersonne(new Personne(String.valueOf((char) ('A' + i))));
        }
        groupe.initialiserChambresParDefaut();
        actualiserPersonnes();
        listeResultat.getItems().clear();
        messageResultat.setText("");
    }

    /**
     * Met à jour toutes les listes et ComboBox contenant les personnes du groupe.
     */
    private void actualiserPersonnes() {
        listePersonnes.getItems().clear();
        personne1.getItems().clear();
        personne2.getItems().clear();
        personnePreferences.getItems().clear();
        echangePersonne1.getItems().clear();
        echangePersonne2.getItems().clear();
        listeRelations.getItems().clear();
        ordrePreferences.clear();

        if (groupe == null) {
            return;
        }

        for (Personne personne : groupe.getPersonnes()) {
            listePersonnes.getItems().add(personne.getNom());
            personne1.getItems().add(personne);
            personne2.getItems().add(personne);
            personnePreferences.getItems().add(personne);
            echangePersonne1.getItems().add(personne);
            echangePersonne2.getItems().add(personne);
        }

        actualiserRelations();
    }

    /**
     * Met à jour l'affichage des relations symétriques dans la ListView dédiée.
     */
    private void actualiserRelations() {
        listeRelations.getItems().clear();

        if (groupe == null) {
            return;
        }

        for (Personne personne : groupe.getPersonnes()) {
            for (Personne relation : personne.getRelations()) {
                if (personne.getNom().compareTo(relation.getNom()) < 0) {
                    listeRelations.getItems().add(
                        personne.getNom() + " ↔ " + relation.getNom()
                    );
                }
            }
        }
    }

    /**
     * Ajoute une relation symétrique "ne s'aiment pas" entre deux personnes sélectionnées.
     */
    @FXML
    private void ajouterRelation() {
        try {
            verifierGroupe();
            Personne p1 = personne1.getValue();
            Personne p2 = personne2.getValue();
            verifierRelation(p1, p2);
            groupe.ajouterRelation(p1, p2);
            actualiserRelations();
            messageRelations.setText(
                "Relation ajoutée entre " + p1.getNom() + " et " + p2.getNom() + "."
            );
        } catch (IllegalArgumentException e) {
            messageRelations.setText(e.getMessage());
        }
    }

    /**
     * Vérifie qu'une relation peut être ajoutée entre deux personnes.
     *
     * @param p1 la première personne sélectionnée
     * @param p2 la seconde personne sélectionnée
     * @throws IllegalArgumentException si la relation est impossible ou existe déjà
     */
    private void verifierRelation(Personne p1, Personne p2) {
        if (p1 == null || p2 == null) {
            throw new IllegalArgumentException("Sélectionnez deux personnes.");
        }
        if (p1 == p2) {
            throw new IllegalArgumentException(
                "Une personne ne peut pas être en relation avec elle-même."
            );
        }
        if (p1.getRelations().contains(p2)) {
            throw new IllegalArgumentException("Cette relation existe déjà.");
        }
    }

    /**
     * Enregistre l'ordre de préférence des chambres (numériques ou alphanumériques)
     * pour la personne sélectionnée.
     */
    @FXML
    private void enregistrerPreferences() {
        if (groupe == null) {
            messagePreferences.setText("Créez d'abord un groupe.");
            return;
        }
        Personne personne = personnePreferences.getValue();
        if (personne == null) {
            messagePreferences.setText("Sélectionnez une personne.");
            return;
        }
        try {
            personne.definirPreferences(lirePreferences(ordrePreferences.getText().trim()));
            messagePreferences.setText(
                "Préférences enregistrées pour " + personne.getNom() + "."
            );
        } catch (IllegalArgumentException e) {
            messagePreferences.setText("Erreur : " + e.getMessage());
        }
    }

    /**
     * Transforme la saisie de l'utilisateur en préférences.
     *
     * @param saisie les chambres de la préférée à la moins préférée, séparées par des espaces ou des virgules
     * @return les préférences (chambre vers rang)
     * @throws IllegalArgumentException si la saisie est vide, incomplète ou contient une chambre inconnue
     */
    private Map<String, Integer> lirePreferences(String saisie) {
        if (saisie.isEmpty()) {
            throw new IllegalArgumentException("Veuillez saisir l'ordre des chambres.");
        }
        String[] chambres = saisie.split("[,\\s]+");
        if (chambres.length != groupe.getNombreChambres()) {
            throw new IllegalArgumentException(
                "Vous devez classer exactement " + groupe.getNombreChambres() + " chambres."
            );
        }
        Map<String, Integer> preferences = new HashMap<>();
        for (int i = 0; i < chambres.length; i++) {
            String chambre = chambres[i].trim();
            if (!groupe.getChambres().isEmpty() && !groupe.contientChambre(chambre)) {
                throw new IllegalArgumentException("Chambre inconnue : " + chambre);
            }
            preferences.put(chambre, i + 1);
        }
        return preferences;
    }

    /**
     * Vérifie que le groupe existe et que chaque personne a des préférences complètes.
     *
     * @throws IllegalArgumentException si le groupe est absent ou si des préférences manquent
     */
    private void verifierPreferencesCompletes() {
        verifierGroupe();

        List<Personne> incompletes = groupe.verifierPreferences();
        if (!incompletes.isEmpty()) {
            String noms = incompletes.stream()
                .map(Personne::getNom)
                .collect(Collectors.joining(", "));
            throw new IllegalArgumentException(
                "Préférences manquantes ou incomplètes pour : " + noms + "."
            );
        }
    }

    /**
     * Sauvegarde le groupe courant et son affectation dans un fichier texte choisi par l'utilisateur.
     */
    @FXML
    private void sauvegarderGroupe() {
        if (groupe == null) {
            messageConfiguration.setText("Aucun groupe à sauvegarder.");
            return;
        }
        if (affectationCourante == null) {
            messageConfiguration.setText("Générez d'abord une affectation avant de sauvegarder.");
            return;
        }

        Window fenetre = ecranConfiguration.getScene().getWindow();
        FileChooser fileChooser = creerFileChooser("Sauvegarder le groupe");
        fileChooser.setInitialFileName("groupe.txt");
        File fichier = fileChooser.showSaveDialog(fenetre);
        if (fichier != null && estFichierCharge(fichier)) {
            messageConfiguration.setText("Choisissez un fichier différent de celui du groupe chargé.");
            return;
        }

        if (fichier != null) {
            try {
                gestionFichier.sauvegarder(groupe, affectationCourante, fichier.getAbsolutePath());
                messageConfiguration.setText(
                    "Groupe sauvegardé dans : " + fichier.getName()
                );
            } catch (IOException | IllegalArgumentException e) {
                messageConfiguration.setText(
                    "Erreur lors de la sauvegarde : " + e.getMessage()
                );
            }
        }
    }
    
    /**
     * Charge un groupe depuis un fichier texte choisi par l'utilisateur.
     */
    @FXML
    private void chargerGroupe() {
        Window fenetre = ecranConfiguration.getScene().getWindow();
        FileChooser fileChooser = creerFileChooser("Charger un groupe");
        File fichier = fileChooser.showOpenDialog(fenetre);

        if (fichier != null) {
            try {
                groupe = gestionFichier.charger(fichier.getAbsolutePath());
                fichierCharge = fichier;
                affectationCourante = null;
                nombrePersonnes.setText(String.valueOf(groupe.getNombreChambres()));
                actualiserPersonnes();
                listeResultat.getItems().clear();
                messageResultat.setText("");
                messageConfiguration.setText(
                    "Groupe chargé depuis : " + fichier.getName()
                );
            } catch (IOException | IllegalArgumentException e) {
                messageConfiguration.setText(
                    "Impossible de charger le fichier : " + e.getMessage()
                );
            }
        }
    }

    /**
     * Dit si un fichier est celui d'où vient le groupe actuel.
     *
     * @param fichier le fichier choisi pour la sauvegarde
     * @return true si c'est le fichier du groupe chargé
     */
    private boolean estFichierCharge(File fichier) {
        return fichierCharge != null && fichier.getAbsoluteFile().toPath().normalize()
                .equals(fichierCharge.getAbsoluteFile().toPath().normalize());
    }

    /**
     * Configure un sélecteur de fichiers filtré sur les fichiers texte.
     *
     * @param titre le titre de la boîte de dialogue
     * @return le FileChooser configuré
     */
    private FileChooser creerFileChooser(String titre) {
        FileChooser choix = new FileChooser();
        choix.setTitle(titre);
        choix.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Fichiers texte", "*.txt")
        );
        return choix;
    }

    /**
     * Vérifie qu'un groupe a bien été créé.
     *
     * @throws IllegalArgumentException si aucun groupe n'est initialisé
     */
    private void verifierGroupe() {
        if (groupe == null) {
            throw new IllegalArgumentException(
                "Créez d'abord un groupe dans Configuration."
            );
        }
    }

    /**
     * Génère une affectation optimisée et bascule vers l'écran Résultat.
     */
    @FXML
    private void genererAffectation() {
        try {
            verifierPreferencesCompletes();

            affectationCourante = optimiseur.optimiser(groupe, OptimiseurChambres.NB_REDEMARRAGES);
            actualiserResultat();
            messageAffectation.setText("Affectation optimisée générée avec succès.");
            afficherEcran(ecranResultat);

        } catch (IllegalArgumentException e) {
            messageAffectation.setText(e.getMessage());
        }
    }

    /**
     * Échange manuellement les chambres de deux personnes sélectionnées et recalcule le coût.
     */
    @FXML
    private void echangerChambres() {
        if (affectationCourante == null) {
            messageResultat.setText("Générez d'abord une affectation.");
            return;
        }

        Personne p1 = echangePersonne1.getValue();
        Personne p2 = echangePersonne2.getValue();

        if (p1 == null || p2 == null) {
            messageResultat.setText("Sélectionnez deux personnes pour l'échange.");
            return;
        }

        if (p1 == p2) {
            messageResultat.setText("Sélectionnez deux personnes différentes.");
            return;
        }

        affectationCourante.echangerChambres(p1, p2);
        actualiserResultat();
    }

    /**
     * Met à jour la liste des affectations au format "Personne:Chambre" et le coût de jalousie.
     */
    private void actualiserResultat() {
        listeResultat.getItems().clear();

        if (groupe == null || affectationCourante == null) {
            return;
        }

        for (Personne p : groupe.getPersonnes()) {
            String chambre = affectationCourante.getChambre(p);
            String statutJalousie = CalculJalousie.estJalouse(p, affectationCourante)
                ? " (jalouse)"
                : "";
            listeResultat.getItems().add(p.getNom() + ":" + chambre + statutJalousie);
        }

        int cout = CalculJalousie.calculerCout(affectationCourante);
        messageResultat.setText("Nombre de personnes jalouses (coût) : " + cout);
    }

    /**
     * Initialise le contrôleur après le chargement du fichier FXML.
     */
    @FXML
    private void initialize() {
        // Initialisation gérée à la création ou au chargement d'un groupe
    }
}