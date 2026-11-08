package model;

import java.util.HashMap;
import java.util.Map;

public class Affectation {

    private HashMap<Personne, Integer> affectations;
    private Groupe groupe;

    // Constructeur sans groupe
    public Affectation() {
        this.affectations = new HashMap<>();
    }

    // Constructeur utilisé par AlgorithmeNaif
    public Affectation(Groupe groupe) {
        if (groupe == null) {
            throw new IllegalArgumentException("Groupe invalide.");
        }

        this.groupe = groupe;
        this.affectations = new HashMap<>();
    }

    public void attribuerChambre(Personne personne, int numeroChambre) {
        if (personne == null) {
            throw new IllegalArgumentException("Personne invalide.");
        }

        if (numeroChambre < 1) {
            throw new IllegalArgumentException("Numéro de chambre invalide.");
        }

        if (!estChambreLibre(numeroChambre)
                && !Integer.valueOf(numeroChambre).equals(affectations.get(personne))) {
            throw new IllegalArgumentException("Cette chambre est déjà occupée.");
        }

        affectations.put(personne, numeroChambre);
    }

    public boolean estChambreLibre(int numeroChambre) {
        return !affectations.containsValue(numeroChambre);
    }

    public Integer getChambre(Personne personne) {
        return affectations.get(personne);
    }

    public void echangerChambres(Personne p1, Personne p2) {
        if (!affectations.containsKey(p1) || !affectations.containsKey(p2)) {
            throw new IllegalArgumentException(
                "Les deux personnes doivent avoir une chambre."
            );
        }

        int chambre1 = affectations.get(p1);
        int chambre2 = affectations.get(p2);

        affectations.put(p1, chambre2);
        affectations.put(p2, chambre1);
    }

    public Map<Personne, Integer> getAffectations() {
        return new HashMap<>(affectations);
    }

    public Groupe getGroupe() {
        return groupe;
    }

    @Override
    public String toString() {
        StringBuilder resultat = new StringBuilder();

        for (Map.Entry<Personne, Integer> entree : affectations.entrySet()) {
            resultat.append(entree.getKey().getNom())
                    .append(" -> Chambre ")
                    .append(entree.getValue())
                    .append("\n");
        }

        return resultat.toString();
    }
}