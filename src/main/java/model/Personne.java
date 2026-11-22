package model;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Représente un participant au voyage avec son nom, ses préférences strictes
 * sur les chambres et l'ensemble des personnes qu'il n'apprécie pas.
 */
public class Personne {

    /** Nom identifiant la personne dans le groupe. */
    private String nom;

    /** Association entre un numéro de chambre et son rang de préférence (1 = préférée). */
    private Map<Integer, Integer> preferences;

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
     * @return une carte associant chaque numéro de chambre à son rang de préférence
     */
    public Map<Integer, Integer> getPreferences() {
        return Collections.unmodifiableMap(preferences);
    }

    /**
     * Remplace l'ensemble des préférences de la personne.
     *
     * @param preferences la nouvelle carte de préférences (chambre -> rang)
     * @throws IllegalArgumentException si les préférences sont invalides ou incomplètes
     */
    public void setPreferences(Map<Integer, Integer> preferences) {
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
     * @throws IllegalArgumentException si l'ensemble est nul, contient null ou contient la personne elle-même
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
     * @param preferences la carte associant chaque chambre (1..n) à un rang unique (1..n)
     * @throws IllegalArgumentException si les numéros de chambres ou les rangs sont invalides ou dupliqués
     */
    public void definirPreferences(Map<Integer, Integer> preferences) {
        if (preferences == null || preferences.isEmpty()) {
            throw new IllegalArgumentException("Les préférences ne peuvent pas être vides.");
        }

        int n = preferences.size();
        Set<Integer> rangs = new HashSet<>();

        for (Map.Entry<Integer, Integer> entree : preferences.entrySet()) {
            Integer chambre = entree.getKey();
            Integer rang = entree.getValue();

            if (chambre == null || rang == null || chambre < 1 || chambre > n) {
                throw new IllegalArgumentException("Numéro de chambre invalide.");
            }

            if (rang < 1 || rang > n || !rangs.add(rang)) {
                throw new IllegalArgumentException(
                    "Les rangs doivent être uniques et compris entre 1 et " + n
                );
            }
        }

        this.preferences = new HashMap<>(preferences);
    }

    /**
     * Retourne le numéro de la chambre placée au rang demandé.
     *
     * @param rang le rang recherché (1 pour la chambre préférée)
     * @return le numéro de la chambre correspondante
     * @throws IllegalArgumentException si le rang est hors bornes
     * @throws IllegalStateException si aucune chambre ne correspond à ce rang
     */
    public int getChambreAuRang(int rang) {
        if (rang < 1 || rang > preferences.size()) {
            throw new IllegalArgumentException("Rang de préférence invalide.");
        }

        for (Map.Entry<Integer, Integer> entree : preferences.entrySet()) {
            if (entree.getValue() == rang) {
                return entree.getKey();
            }
        }

        throw new IllegalStateException("Aucune chambre trouvée pour ce rang.");
    }

    /**
     * Ajoute ou met à jour individuellement la préférence pour une chambre donnée.
     *
     * @param numeroChambre le numéro de la chambre
     * @param rang le rang attribué à cette chambre
     * @throws IllegalArgumentException si la chambre ou le rang est invalide ou déjà utilisé
     */
    public void ajouterPreference(int numeroChambre, int rang) {
        if (numeroChambre < 1 || rang < 1) {
            throw new IllegalArgumentException("Chambre ou rang invalide.");
        }

        for (Map.Entry<Integer, Integer> entree : preferences.entrySet()) {
            if (!entree.getKey().equals(numeroChambre) && entree.getValue() == rang) {
                throw new IllegalArgumentException("Ce rang est déjà utilisé.");
            }
        }

        preferences.put(numeroChambre, rang);
    }

    /**
     * Indique si cette personne préfère strictement {@code chambre1} à {@code chambre2}.
     *
     * @param chambre1 le numéro de la première chambre
     * @param chambre2 le numéro de la seconde chambre
     * @return {@code true} si {@code chambre1} a un meilleur rang que {@code chambre2}, {@code false} sinon
     * @throws IllegalArgumentException si l'une des chambres n'est pas référencée dans les préférences
     */
    public boolean prefere(int chambre1, int chambre2) {
        Integer rang1 = preferences.get(chambre1);
        Integer rang2 = preferences.get(chambre2);

        if (rang1 == null || rang2 == null) {
            throw new IllegalArgumentException("Chambre inconnue dans les préférences.");
        }

        return rang1 < rang2;
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(nom);
    }

    @Override
    public String toString() {
        return nom;
    }
}