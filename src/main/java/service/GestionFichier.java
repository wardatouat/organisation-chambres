
package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import model.Groupe;
import model.Personne;

public class GestionFichier {

    // Sauvegarder un groupe dans un fichier texte
    public void sauvegarder(Groupe groupe, String chemin) throws IOException {

        if (groupe == null || chemin == null || chemin.isBlank()) {
            throw new IllegalArgumentException("Paramètres invalides.");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(chemin))) {

            writer.write("NOMBRE=" + groupe.getPersonnes().size());
            writer.newLine();

            // Sauvegarde des personnes et de leurs préférences
            for (Personne personne : groupe.getPersonnes()) {

                writer.write("PERSONNE=" + personne.getNom());
                writer.newLine();

                writer.write("PREFERENCES=");
                boolean premiere = true;

                for (Entry<String, Integer> entree :
                        personne.getPreferences().entrySet()) {

                    if (!premiere) {
                        writer.write(",");
                    }

                    writer.write(entree.getKey() + ":" + entree.getValue());
                    premiere = false;
                }

                writer.newLine();
            }

            // Sauvegarde des relations
            for (Personne personne : groupe.getPersonnes()) {

                for (Personne relation : personne.getRelations()) {

                    if (personne.getNom().compareTo(relation.getNom()) < 0) {
                        writer.write("RELATION="
                                + personne.getNom() + "," + relation.getNom());
                        writer.newLine();
                    }
                }
            }
        }
    }

    // Charger un groupe depuis un fichier
    public Groupe charger(String chemin) throws IOException {

        if (chemin == null || chemin.isBlank()) {
            throw new IllegalArgumentException("Chemin invalide.");
        }

        Groupe groupe = new Groupe("Groupe");

        try (BufferedReader reader = Files.newBufferedReader(Path.of(chemin))) {

            String ligne;
            Personne personneActuelle = null;

                Map<Personne, Map<String, Integer>> preferencesEnAttente =
                    new HashMap<>();

            while ((ligne = reader.readLine()) != null) {

                if (ligne.startsWith("PERSONNE=")) {

                    String nom = ligne.substring("PERSONNE=".length());

                    personneActuelle = new Personne(nom);
                    groupe.ajouterPersonne(personneActuelle);

                    preferencesEnAttente.put(
                            personneActuelle, new HashMap<>());

                } else if (ligne.startsWith("PREFERENCES=")) {

                    if (personneActuelle == null) {
                        throw new IOException("Préférences sans personne.");
                    }

                    String contenu = ligne.substring("PREFERENCES=".length());

                    if (!contenu.isEmpty()) {
                        for (String element : contenu.split(",")) {

                            String[] valeurs = element.split(":");

                            if (valeurs.length != 2) {
                                throw new IOException(
                                        "Format de préférence invalide.");
                            }

                            String chambre = valeurs[0];
                            int rang = Integer.parseInt(valeurs[1]);

                            preferencesEnAttente.get(personneActuelle)
                                    .put(chambre, rang);
                        }
                    }

                } else if (ligne.startsWith("RELATION=")) {

                    String contenu = ligne.substring("RELATION=".length());
                    String[] noms = contenu.split(",", 2);

                    if (noms.length != 2) {
                        throw new IOException("Format de relation invalide.");
                    }

                    Personne p1 = groupe.trouverPersonne(noms[0]);
                    Personne p2 = groupe.trouverPersonne(noms[1]);

                    if (p1 == null || p2 == null) {
                        throw new IOException(
                                "Personne inconnue dans une relation.");
                    }

                    groupe.ajouterRelation(p1, p2);
                }
            }

            // Application des préférences après lecture complète
                for (Map.Entry<Personne, Map<String, Integer>> entree :
                    preferencesEnAttente.entrySet()) {

                if (!entree.getValue().isEmpty()) {
                    entree.getKey().definirPreferences(entree.getValue());
                }
            }

        } catch (NumberFormatException e) {
            throw new IOException("Une valeur numérique est invalide.", e);
        } catch (IllegalArgumentException e) {
            throw new IOException("Les données du fichier sont invalides.", e);
        }

        return groupe;
    }
}
