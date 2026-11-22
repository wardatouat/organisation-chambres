package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente un groupe de voyageurs et le graphe non orienté de leurs incompatibilités.
 * Le nombre de chambres disponibles est toujours égal au nombre de membres du groupe.
 */
public class Groupe {

    /** Nom du groupe de voyage. */
    private String nom;

    /** Liste ordonnée des personnes appartenant au groupe. */
    private List<Personne> membres;

    /**
     * Construit un nouveau groupe vide portant le nom spécifié.
     *
     * @param nom le nom du groupe
     */
    public Groupe(String nom) {
        this.nom = (nom == null || nom.isBlank()) ? "Groupe" : nom.trim();
        this.membres = new ArrayList<>();
    }

    /**
     * Retourne le nom du groupe.
     *
     * @return le nom du groupe
     */
    public String getNom() {
        return nom;
    }

    /**
     * Modifie le nom du groupe.
     *
     * @param nom le nouveau nom du groupe
     */
    public void setNom(String nom) {
        if (nom != null && !nom.isBlank()) {
            this.nom = nom.trim();
        }
    }

    /**
     * Retourne une vue non modifiable des personnes du groupe.
     *
     * @return la liste des membres du groupe
     */
    public List<Personne> getPersonnes() {
        return Collections.unmodifiableList(membres);
    }

    /**
     * Remplace la liste des personnes du groupe.
     *
     * @param personnes la nouvelle liste de membres
     * @throws IllegalArgumentException si la liste est nulle
     */
    public void setPersonnes(List<Personne> personnes) {
        if (personnes == null) {
            throw new IllegalArgumentException("La liste des personnes ne peut pas être nulle.");
        }
        this.membres = new ArrayList<>(personnes);
    }

    /**
     * Ajoute une nouvelle personne au groupe en vérifiant l'unicité de son nom.
     *
     * @param membre la personne à ajouter
     * @throws IllegalArgumentException si la personne est nulle ou existe déjà
     */
    public void ajouterPersonne(Personne membre) {
        if (membre == null) {
            throw new IllegalArgumentException("Personne invalide.");
        }

        if (trouverPersonne(membre.getNom()) != null) {
            throw new IllegalArgumentException("Cette personne existe déjà.");
        }

        membres.add(membre);
    }

    /**
     * Recherche une personne dans le groupe à partir de son nom exact.
     *
     * @param nom le nom de la personne recherchée
     * @return la {@link Personne} correspondante, ou {@code null} si introuvable
     */
    public Personne trouverPersonne(String nom) {
        if (nom == null) {
            return null;
        }
        for (Personne membre : membres) {
            if (membre.getNom().equals(nom)) {
                return membre;
            }
        }
        return null;
    }

    /**
     * Ajoute une relation symétrique "ne s'aiment pas" entre deux membres du groupe.
     *
     * @param p1 la première personne
     * @param p2 la seconde personne
     * @throws IllegalArgumentException si l'une des personnes est nulle ou identique à l'autre
     */
    public void ajouterRelation(Personne p1, Personne p2) {
        if (p1 == null || p2 == null || p1 == p2) {
            throw new IllegalArgumentException("Relation invalide.");
        }

        p1.ajouterRelation(p2);
        p2.ajouterRelation(p1);
    }

    /**
     * Vérifie que chaque membre du groupe a renseigné ses préférences sur toutes les chambres.
     *
     * @return la liste des personnes dont les préférences sont absentes ou incomplètes
     */
    public List<Personne> verifierPreferences() {
        List<Personne> personnesIncompletes = new ArrayList<>();

        for (Personne personne : membres) {
            if (personne.getPreferences().size() != membres.size()) {
                personnesIncompletes.add(personne);
            }
        }

        return personnesIncompletes;
    }

    /**
     * Retourne le nombre de chambres disponibles, égal au nombre de membres du groupe.
     *
     * @return le nombre de chambres
     */
    public int getNombreChambres() {
        return membres.size();
    }
}