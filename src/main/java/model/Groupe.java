package model;


import java.util.ArrayList;
import java.util.List;

public class Groupe {
    // Attributs
    private List<Personne> membres;

    // Constructeur
    public Groupe(String nom) {
        this.membres = new ArrayList<>();
    }

    // Getters and setters
    public List<Personne> getPersonnes() {
        return membres;
    }

    public void setPersonnes(List<Personne> personnes) {
        this.membres = personnes;
    }

    // Gestion des membres du groupe
    public void ajouterPersonne(Personne membre) {
        this.membres.add(membre);
    }

    public Personne trouverPersonne(String nom) {
        for (Personne membre : membres) {
            if (membre.getNom().equals(nom)) {
                return membre;
            }
        }
        return null; // Retourne null si la personne n'est pas trouvée
    }

    public void ajouterRelation(Personne p1, Personne p2) {
        p1.ajouterRelation(p2);
        p2.ajouterRelation(p1);
    }

    public List<Personne> verifierPreferences() {
        List<Personne> personnesAvecConflits = new ArrayList<>();
        for (Personne membre : membres) {
            if(membre.getPreferences().size() != membres.size()) {
                personnesAvecConflits.add(membre);
            }
        }
        return personnesAvecConflits;
    }


   
}