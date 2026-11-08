
package model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Personne {

    private String nom;
    private HashMap<Integer, Integer> preferences;
    private HashSet<Personne> relations;

    // Constructeur principal
    public Personne(String nom) {
        setNom(nom);
        this.preferences = new HashMap<>();
        this.relations = new HashSet<>();
    }

    // Deuxième constructeur conservé pour compatibilité
    public Personne(String nom, String prenom, int age) {
        this(nom);
    }

    // Getters et setters
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Nom invalide.");
        }
        this.nom = nom.trim();
    }

    public HashMap<Integer, Integer> getPreferences() {
        return preferences;
    }

    public void setPreferences(HashMap<Integer, Integer> preferences) {
        definirPreferences(preferences);
    }

    public Set<Personne> getRelations() {
        return relations;
    }

    public void setRelations(HashSet<Personne> relations) {
        if (relations == null || relations.contains(null)
                || relations.contains(this)) {
            throw new IllegalArgumentException("Relations invalides.");
        }
        this.relations = new HashSet<>(relations);
    }

    // Ajouter une relation de jalousie
    public void ajouterRelation(Personne personne) {
        if (personne == null || personne == this) {
            throw new IllegalArgumentException("Relation invalide.");
        }
        relations.add(personne);
    }

    // Définir toutes les préférences
    public void definirPreferences(Map<Integer, Integer> preferences) {

        if (preferences == null || preferences.isEmpty()) {
            throw new IllegalArgumentException(
                "Les préférences ne peuvent pas être vides."
            );
        }

        int n = preferences.size();
        HashSet<Integer> rangs = new HashSet<>();

        for (Map.Entry<Integer, Integer> entree : preferences.entrySet()) {

            Integer chambre = entree.getKey();
            Integer rang = entree.getValue();

            if (chambre == null || rang == null
                    || chambre < 1 || chambre > n) {
                throw new IllegalArgumentException(
                    "Numéro de chambre invalide."
                );
            }

            if (rang < 1 || rang > n || !rangs.add(rang)) {
                throw new IllegalArgumentException(
                    "Les rangs doivent être uniques et compris entre 1 et " + n
                );
            }
        }

        this.preferences = new HashMap<>(preferences);
    }

    // Obtenir la chambre préférée au rang demandé
    public int getChambreAuRang(int rang) {

        if (rang < 1 || rang > preferences.size()) {
            throw new IllegalArgumentException(
                "Rang de préférence invalide."
            );
        }

        for (Map.Entry<Integer, Integer> entree : preferences.entrySet()) {
            if (entree.getValue() == rang) {
                return entree.getKey();
            }
        }

        throw new IllegalStateException(
            "Aucune chambre trouvée pour ce rang."
        );
    }

    // Ajouter une préférence individuellement
    public void ajouterPreference(int numeroChambre, int rang) {

        if (numeroChambre < 1 || rang < 1) {
            throw new IllegalArgumentException(
                "Chambre ou rang invalide."
            );
        }

        for (Map.Entry<Integer, Integer> entree : preferences.entrySet()) {

            if (!entree.getKey().equals(numeroChambre)
                    && entree.getValue() == rang) {
                throw new IllegalArgumentException(
                    "Ce rang est déjà utilisé."
                );
            }
        }

        preferences.put(numeroChambre, rang);
    }

    // Vérifier si une chambre est préférée à une autre
    public boolean prefere(int chambre1, int chambre2) {

        Integer rang1 = preferences.get(chambre1);
        Integer rang2 = preferences.get(chambre2);

        if (rang1 == null || rang2 == null) {
            throw new IllegalArgumentException(
                "Chambre inconnue dans les préférences."
            );
        }

        return rang1 < rang2;
    }

    @Override
    public String toString() {
        return nom;
    }
}
