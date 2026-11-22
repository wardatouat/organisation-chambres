package model;

import java.util.HashMap;
import java.util.Map;

/**
 * Représente une bijection associant chaque personne d'un groupe à un numéro de chambre unique.
 */
public class Affectation {

    /** Association entre chaque personne et le numéro de la chambre qui lui est attribuée. */
    private final Map<Personne, Integer> affectations;

    /** Groupe de référence associé à cette affectation. */
    private Groupe groupe;

    /**
     * Construit une affectation vide sans groupe associé.
     */
    public Affectation() {
        this.affectations = new HashMap<>();
    }

    /**
     * Construit une affectation vide rattachée à un groupe donné.
     *
     * @param groupe le groupe concerné par l'affectation
     * @throws IllegalArgumentException si le groupe est nul
     */
    public Affectation(Groupe groupe) {
        if (groupe == null) {
            throw new IllegalArgumentException("Groupe invalide.");
        }
        this.groupe = groupe;
        this.affectations = new HashMap<>();
    }

    /**
     * Attribue une chambre libre à une personne.
     *
     * @param personne la personne recevant la chambre
     * @param numeroChambre le numéro de la chambre attribuée (supérieur ou égal à 1)
     * @throws IllegalArgumentException si la personne est nulle, le numéro invalide ou la chambre déjà occupée
     */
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

    /**
     * Vérifie si une chambre n'est actuellement attribuée à aucune personne.
     *
     * @param numeroChambre le numéro de la chambre à vérifier
     * @return {@code true} si la chambre est disponible, {@code false} sinon
     */
    public boolean estChambreLibre(int numeroChambre) {
        return !affectations.containsValue(numeroChambre);
    }

    /**
     * Retourne le numéro de la chambre attribuée à une personne donnée.
     *
     * @param personne la personne recherchée
     * @return le numéro de sa chambre, ou {@code null} si aucune chambre ne lui est attribuée
     */
    public Integer getChambre(Personne personne) {
        return affectations.get(personne);
    }

    /**
     * Échange les chambres attribuées à deux personnes du groupe.
     *
     * @param p1 la première personne
     * @param p2 la seconde personne
     * @throws IllegalArgumentException si l'une des deux personnes ne possède pas encore de chambre
     */
    public void echangerChambres(Personne p1, Personne p2) {
        if (!affectations.containsKey(p1) || !affectations.containsKey(p2)) {
            throw new IllegalArgumentException("Les deux personnes doivent avoir une chambre.");
        }

        int chambre1 = affectations.get(p1);
        int chambre2 = affectations.get(p2);

        affectations.put(p1, chambre2);
        affectations.put(p2, chambre1);
    }

    /**
     * Retourne une copie de la carte des affectations courantes.
     *
     * @return une carte associant chaque personne à son numéro de chambre
     */
    public Map<Personne, Integer> getAffectations() {
        return new HashMap<>(affectations);
    }

    /**
     * Retourne le groupe associé à cette affectation.
     *
     * @return le groupe de référence
     */
    public Groupe getGroupe() {
        return groupe;
    }

    @Override
    public String toString() {
        StringBuilder resultat = new StringBuilder();
        if (groupe != null) {
            for (Personne p : groupe.getPersonnes()) {
                resultat.append(p.getNom())
                        .append(":")
                        .append(affectations.get(p))
                        .append("\n");
            }
        } else {
            for (Map.Entry<Personne, Integer> entree : affectations.entrySet()) {
                resultat.append(entree.getKey().getNom())
                        .append(":")
                        .append(entree.getValue())
                        .append("\n");
            }
        }
        return resultat.toString();
    }
}