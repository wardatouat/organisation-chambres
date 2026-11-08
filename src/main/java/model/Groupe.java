package model;

import java.util.ArrayList;
import java.util.List;

public class Groupe {

    private List<Personne> membres;

    public Groupe(String nom) {
        this.membres = new ArrayList<>();
    }

    public List<Personne> getPersonnes() {
        return membres;
    }

    public void setPersonnes(List<Personne> personnes) {
        this.membres = new ArrayList<>(personnes);
    }

    public void ajouterPersonne(Personne membre) {
        if (membre == null) {
            throw new IllegalArgumentException("Personne invalide.");
        }

        if (trouverPersonne(membre.getNom()) != null) {
            throw new IllegalArgumentException("Cette personne existe déjà.");
        }

        membres.add(membre);
    }

    public Personne trouverPersonne(String nom) {
        for (Personne membre : membres) {
            if (membre.getNom().equals(nom)) {
                return membre;
            }
        }
        return null;
    }

    public void ajouterRelation(Personne p1, Personne p2) {
        if (p1 == null || p2 == null || p1 == p2) {
            throw new IllegalArgumentException("Relation invalide.");
        }

        p1.ajouterRelation(p2);
        p2.ajouterRelation(p1);
    }

    public List<Personne> verifierPreferences() {
        List<Personne> personnesIncompletes = new ArrayList<>();

        for (Personne personne : membres) {
            if (personne.getPreferences().size() != membres.size()) {
                personnesIncompletes.add(personne);
            }
        }

        return personnesIncompletes;
    }

    // Nombre de chambres disponibles pour le groupe
    public int getNombreChambres() {
        return membres.size();
    }
}