package model;


public class Affectation {
    private Personne personne;
    private Groupe groupe;

    public Affectation(Personne personne, Groupe groupe) {
        this.personne = personne;
        this.groupe = groupe;
    }

    public Personne getPersonne() {
        return personne;
    }

    public void setPersonne(Personne personne) {
        this.personne = personne;
    }

    public Groupe getGroupe() {
        return groupe;
    }

    public void setGroupe(Groupe groupe) {
        this.groupe = groupe;
    }
}