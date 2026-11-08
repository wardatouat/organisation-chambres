
package ui;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import model.Groupe;
import model.Personne;
import service.GestionFichier;

public class MainController {

    private static final String FICHIER_SAUVEGARDE = "groupe.txt";

    // Les cinq écrans
    @FXML private VBox ecranConfiguration;
    @FXML private VBox ecranRelations;
    @FXML private VBox ecranPreferences;
    @FXML private VBox ecranAffectation;
    @FXML private VBox ecranResultat;

    // Configuration
    @FXML private TextField nombrePersonnes;
    @FXML private ListView<String> listePersonnes;
    @FXML private Label messageConfiguration;

    // Relations
    @FXML private ComboBox<Personne> personne1;
    @FXML private ComboBox<Personne> personne2;
    @FXML private ListView<String> listeRelations;
    @FXML private Label messageRelations;

    // Préférences
    @FXML private ComboBox<Personne> personnePreferences;
    @FXML private TextField ordrePreferences;
    @FXML private Label messagePreferences;

    // Affectation
    @FXML private Label messageAffectation;

    private Groupe groupe;
    private final GestionFichier gestionFichier = new GestionFichier();

    // Navigation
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

    @FXML
    private void showConfiguration() {
        afficherEcran(ecranConfiguration);
    }

    @FXML
    private void showRelations() {
        afficherEcran(ecranRelations);
    }

    @FXML
    private void showPreferences() {
        afficherEcran(ecranPreferences);
    }

    @FXML
    private void showAffectation() {
        afficherEcran(ecranAffectation);
    }

    @FXML
    private void showResult() {
        afficherEcran(ecranResultat);
    }

    // Création du groupe
    @FXML
    private void creerGroupe() {
        try {
            int nombre = Integer.parseInt(nombrePersonnes.getText().trim());

            if (nombre < 1 || nombre > 26) {
                throw new IllegalArgumentException(
                    "Le nombre doit être compris entre 1 et 26."
                );
            }

            groupe = new Groupe("Groupe");

            for (int i = 0; i < nombre; i++) {
                String nom = String.valueOf((char) ('A' + i));
                groupe.ajouterPersonne(new Personne(nom));
            }

            actualiserPersonnes();

            messageConfiguration.setText(
                nombre + " personnes ont été créées."
            );

        } catch (NumberFormatException e) {
            messageConfiguration.setText(
                "Veuillez saisir un nombre valide."
            );

        } catch (IllegalArgumentException e) {
            messageConfiguration.setText(e.getMessage());
        }
    }

    // Actualisation des listes
    private void actualiserPersonnes() {

        listePersonnes.getItems().clear();
        personne1.getItems().clear();
        personne2.getItems().clear();
        personnePreferences.getItems().clear();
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
        }

        actualiserRelations();
    }

    // Actualiser l'affichage des relations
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

    // Ajouter une relation
    @FXML
    private void ajouterRelation() {
        try {
            verifierGroupe();

            Personne p1 = personne1.getValue();
            Personne p2 = personne2.getValue();

            if (p1 == null || p2 == null) {
                throw new IllegalArgumentException(
                    "Sélectionnez deux personnes."
                );
            }

            if (p1 == p2) {
                throw new IllegalArgumentException(
                    "Une personne ne peut pas être en relation avec elle-même."
                );
            }

            if (p1.getRelations().contains(p2)) {
                throw new IllegalArgumentException(
                    "Cette relation existe déjà."
                );
            }

            groupe.ajouterRelation(p1, p2);

            actualiserRelations();

            messageRelations.setText("Relation ajoutée.");

        } catch (IllegalArgumentException e) {
            messageRelations.setText(e.getMessage());
        }
    }

    // Enregistrer les préférences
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
            String[] chambres = ordrePreferences.getText().split(",");
            Map<Integer, Integer> preferences = new HashMap<>();

            for (int i = 0; i < chambres.length; i++) {
                int chambre = Integer.parseInt(chambres[i].trim());
                preferences.put(chambre, i + 1);
            }

            personne.definirPreferences(preferences);

            messagePreferences.setText(
                "Préférences enregistrées pour " + personne.getNom()
            );

        } catch (Exception e) {
            messagePreferences.setText(
                "Erreur : vérifiez l'ordre des chambres."
            );
        }
    }

    // Vérifier les préférences de toutes les personnes
    private void verifierPreferencesCompletes() {

        verifierGroupe();

        if (!groupe.verifierPreferences().isEmpty()) {
            throw new IllegalArgumentException(
                "Certaines personnes n'ont pas encore défini leurs préférences."
            );
        }
    }

    // Sauvegarder le groupe
    @FXML
    private void sauvegarderGroupe() {
        if (groupe == null) {
            messageConfiguration.setText("Aucun groupe à sauvegarder.");
            return;
        }

        try {
            gestionFichier.sauvegarder(groupe, FICHIER_SAUVEGARDE);

            messageConfiguration.setText(
                "Groupe sauvegardé avec succès dans groupe.txt."
            );

        } catch (Exception e) {
            messageConfiguration.setText(
                "Erreur lors de la sauvegarde : " + e.getMessage()
            );
        }
    }

    // Charger un groupe
    @FXML
    private void chargerGroupe() {
        try {
            groupe = gestionFichier.charger(FICHIER_SAUVEGARDE);

            nombrePersonnes.setText(
                String.valueOf(groupe.getNombreChambres())
            );

            actualiserPersonnes();

            messageConfiguration.setText("Groupe chargé avec succès.");

        } catch (Exception e) {
            messageConfiguration.setText(
                "Impossible de charger le fichier : " + e.getMessage()
            );
        }
    }

    // Configuration du sélecteur de fichiers
    private FileChooser creerFileChooser() {

        FileChooser choix = new FileChooser();

        choix.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Fichiers texte", "*.txt"
            )
        );

        return choix;
    }

    // Vérifier qu'un groupe existe
    private void verifierGroupe() {
        if (groupe == null) {
            throw new IllegalArgumentException(
                "Créez d'abord un groupe dans Configuration."
            );
        }
    }

    @FXML
    private void genererAffectation() {
        if (groupe == null) {
            messageAffectation.setText("Veuillez d'abord créer un groupe.");
            return;
        }

        if (!groupe.verifierPreferences().isEmpty()) {
            messageAffectation.setText(
                "Veuillez enregistrer les préférences de toutes les personnes."
            );
            return;
        }

        messageAffectation.setText(
            "Le groupe est prêt. L'algorithme sera connecté ici."
        );
    }

    @FXML
    private void initialize() {
        // Hint: initialize() will be called when the associated FXML has been completely loaded.
    }
}
