package model;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Représente un participant au voyage avec son nom, ses préférences strictes
 * sur les chambres (identifiées par leur nom) et l'ensemble des personnes
 * qu'il n'apprécie pas.
 */
public class Personne {

    /** Nom identifiant la personne dans le groupe. */
    private String nom;

    /** Association entre le nom d'une chambre et son rang de préférence (1 = préférée). */
    private Map<String, Integer> preferences;

    /** Ensemble des personnes avec lesquelles cette personne est en conflit. */
    private Set<Personne> relations;

    /**
     * Construit une nouvelle personne avec le nom spécifié.
     *
     * @param nom le nom de la personne (non nul et non vide)
     * @throws IllegalArgumentException si le nom est nul ou vide
     */
    public Personne(String nom) {
        setNom(nom);
        this.preferences = new HashMap<>();
        this.relations = new HashSet<>();
    }

    /**
     * Retourne le nom de la personne.
     *
     * @return le nom de la personne
     */
    public String getNom() {
        return nom;
    }

    /**
     * Modifie le nom de la personne après vérification.
     *
     * @param nom le nouveau nom de la personne
     * @throws IllegalArgumentException si le nom est nul ou vide
     */
    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Nom invalide.");
        }
        this.nom = nom.trim();
    }

    /**
     * Retourne une vue non modifiable des préférences de la personne.
     *
     * @return une carte associant chaque nom de chambre à son rang de préférence
     */
    public Map<String, Integer> getPreferences() {
        return Collections.unmodifiableMap(preferences);
    }

    /**
     * Remplace l'ensemble des préférences de la personne.
     *
     * @param preferences la nouvelle carte de préférences (nom de chambre -> rang)
     * @throws IllegalArgumentException si les préférences sont invalides ou incomplètes
     */
    public void setPreferences(Map<String, Integer> preferences) {
        definirPreferences(preferences);
    }

    /**
     * Retourne une vue non modifiable des personnes que cette personne n'aime pas.
     *
     * @return l'ensemble des personnes en conflit
     */
    public Set<Personne> getRelations() {
        return Collections.unmodifiableSet(relations);
    }

    /**
     * Remplace l'ensemble des relations de conflit de cette personne.
     *
     * @param relations le nouvel ensemble de personnes en conflit
     * @throws IllegalArgumentException si l'ensemble est nul, contient null ou la personne elle-même
     */
    public void setRelations(Set<Personne> relations) {
        if (relations == null || relations.contains(null) || relations.contains(this)) {
            throw new IllegalArgumentException("Relations invalides.");
        }
        this.relations = new HashSet<>(relations);
    }

    /**
     * Ajoute une personne à la liste des personnes non appréciées.
     *
     * @param personne la personne à ajouter en conflit
     * @throws IllegalArgumentException si la personne est nulle ou identique à l'instance courante
     */
    public void ajouterRelation(Personne personne) {
        if (personne == null || personne == this) {
            throw new IllegalArgumentException("Relation invalide.");
        }
        relations.add(personne);
    }

    /**
     * Définit et valide l'ordre complet des préférences sur les n chambres.
     *
     * @param preferences la carte associant chaque nom de chambre à un rang unique (1..n)
     * @throws IllegalArgumentException si les noms de chambres ou les rangs sont invalides ou dupliqués
     */
    public void definirPreferences(Map<String, Integer> preferences) {
        if (preferences == null || preferences.isEmpty()) {
            throw new IllegalArgumentException("Les préférences ne peuvent pas être vides.");
        }

        int n = preferences.size();
        Set<Integer> rangs = new HashSet<>();
        Map<String, Integer> copieNettoyee = new HashMap<>();

        for (Map.Entry<String, Integer> entree : preferences.entrySet()) {
            String chambre = entree.getKey();
            Integer rang = entree.getValue();

            if (chambre == null || chambre.isBlank() || rang == null) {
                throw new IllegalArgumentException("Nom de chambre ou rang invalide.");
            }

            if (rang < 1 || rang > n || !rangs.add(rang)) {
                throw new IllegalArgumentException(
                    "Les rangs doivent être uniques et compris entre 1 et " + n
                );
            }

            copieNettoyee.put(chambre.trim(), rang);
        }

        this.preferences = copieNettoyee;
    }

    /**
     * Retourne le nom de la chambre placée au rang demandé.
     *
     * @param rang le rang recherché (1 pour la chambre préférée)
     * @return le nom de la chambre correspondante
     * @throws IllegalArgumentException si le rang est hors bornes
     * @throws IllegalStateException si aucune chambre ne correspond à ce rang
     */
    public String getChambreAuRang(int rang) {
        if (rang < 1 || rang > preferences.size()) {
            throw new IllegalArgumentException("Rang de préférence invalide.");
        }

        for (Map.Entry<String, Integer> entree : preferences.entrySet()) {
            if (entree.getValue() == rang) {
                return entree.getKey();
            }
        }

        throw new IllegalStateException("Aucune chambre trouvée pour ce rang.");
    }

    /**
     * Ajoute ou met à jour individuellement la préférence pour une chambre donnée.
     *
     * @param nomChambre le nom de la chambre
     * @param rang le rang attribué à cette chambre
     * @throws IllegalArgumentException si le nom ou le rang est invalide ou déjà utilisé
     */
    public void ajouterPreference(String nomChambre, int rang) {
        if (nomChambre == null || nomChambre.isBlank() || rang < 1) {
            throw new IllegalArgumentException("Chambre ou rang invalide.");
        }

        String propre = nomChambre.trim();
        for (Map.Entry<String, Integer> entree : preferences.entrySet()) {
            if (!entree.getKey().equals(propre) && entree.getValue() == rang) {
                throw new IllegalArgumentException("Ce rang est déjà utilisé.");
            }
        }

        preferences.put(propre, rang);
    }

    /**
     * Indique si cette personne préfère strictement {@code chambre1} à {@code chambre2}.
     *
     * @param chambre1 le nom de la première chambre
     * @param chambre2 le nom de la seconde chambre
     * @return {@code true} si {@code chambre1} a un meilleur rang que {@code chambre2}, {@code false} sinon
     * @throws IllegalArgumentException si l'une des chambres n'est pas référencée dans les préférences
     */
    public boolean prefere(String chambre1, String chambre2) {
        Integer rang1 = preferences.get(chambre1);
        Integer rang2 = preferences.get(chambre2);

        if (rang1 == null || rang2 == null) {
            throw new IllegalArgumentException("Chambre inconnue dans les préférences : " + chambre1 + " / " + chambre2);
        }

        return rang1 < rang2;
    }

    /**
     * Compare deux personnes à partir de leur nom.
     *
     * @param o l'objet à comparer
     * @return {@code true} si les deux personnes portent le même nom, {@code false} sinon
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Personne autre)) {
            return false;
        }
        return Objects.equals(nom, autre.nom);
    }

    /**
     * Calcule le code de hachage de la personne à partir de son nom.
     *
     * @return le code de hachage
     */
    @Override
    public int hashCode() {
        return Objects.hash(nom);
    }   

    /**
     * Retourne le nom de la personne.
     *
     * @return la représentation textuelle de la personne
     */

    @Override
    public String toString() {
        return nom;
    }
}