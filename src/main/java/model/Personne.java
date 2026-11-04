package model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;


public class Personne { 

    //Attributs
    private String nom;
    private  HashMap<Integer, Integer> preferences; // Map des préférences de jalousie, où la clé est l'ID de la personne et la valeur est le niveau de jalousie
    private HashSet<Personne> relations; // Ensemble des relations de jalousie avec d'autres personnes

    //Constructeur
    public Personne(String nom, String prenom, int age) {
        this.nom = nom;
        this.preferences = new HashMap<>();
        this.relations = new HashSet<>();
    }

    

    // Getters and setters
    
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public HashMap<Integer, Integer> getPreferences() {
        return preferences;
    }

    public void setPreferences(HashMap<Integer, Integer> preferences) {
        this.preferences = preferences;
    }

    public Set<Personne> getRelations() {
        return relations;
    }

    public void setRelations(HashSet<Personne> relations) {
        this.relations = relations;
    }


    //Gestion des relations et des préférences
    public void ajouterRelation(Personne personne) {
        this.relations.add(personne);
    }

    public void ajouterPreference(int idPersonne, int niveauJalousie) {
        this.preferences.put(idPersonne, niveauJalousie);
    }

    public boolean prefere(int chambre1, int chambre2) {
        Integer rang1 = preferences.get(chambre1);
        Integer rang2 = preferences.get(chambre2);

        if (rang1 == null || rang2 == null) {
            throw new IllegalArgumentException("Chambre inconnue dans les préférences");
        }

        return rang1 < rang2;
    }
}