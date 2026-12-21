package model;

import java.util.HashMap;
import java.util.Map;

/**
 * Représente une bijection associant chaque personne d'un groupe à un nom de chambre unique.
 */
public class Affectation {

    /** Association entre chaque personne et le nom de la chambre qui lui est attribuée. */
    private final Map<Personne, String> affectations;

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
     * Constructeur de copie permettant de dupliquer une affectation lors d'une recherche locale.
     *
     * @param autre l'affectation à copier
     * @throws IllegalArgumentException si l'affectation source est nulle
     */
    public Affectation(Affectation autre) {
        if (autre == null) {
            throw new IllegalArgumentException("Affectation source invalide.");
        }
        this.groupe = autre.groupe;
        this.affectations = new HashMap<>(autre.affectations);
    }

    /**
     * Attribue une chambre libre à une personne.
     *
     * @param personne la personne recevant la chambre
     * @param nomChambre le nom de la chambre attribuée (non nul et non vide)
     * @throws IllegalArgumentException si la personne est nulle, le nom invalide ou la chambre déjà occupée
     */
    public void attribuerChambre(Personne personne, String nomChambre) {
        if (personne == null) {
            throw new IllegalArgumentException("Personne invalide.");
        }

        if (nomChambre == null || nomChambre.isBlank()) {
            throw new IllegalArgumentException("Nom de chambre invalide.");
        }

        String propre = nomChambre.trim();
        if (!estChambreLibre(propre) && !propre.equals(affectations.get(personne))) {
            throw new IllegalArgumentException("Cette chambre est déjà occupée : " + propre);
        }

        affectations.put(personne, propre);
    }

    /**
     * Vérifie si une chambre n'est actuellement attribuée à aucune personne.
     *
     * @param nomChambre le nom de la chambre à vérifier
     * @return {@code true} si la chambre est disponible, {@code false} sinon
     */
    public boolean estChambreLibre(String nomChambre) {
        return nomChambre != null && !affectations.containsValue(nomChambre.trim());
    }

    /**
     * Retourne le nom de la chambre attribuée à une personne donnée.
     *
     * @param personne la personne recherchée
     * @return le nom de sa chambre, ou {@code null} si aucune chambre ne lui est attribuée
     */
    public String getChambre(Personne personne) {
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

        String chambre1 = affectations.get(p1);
        String chambre2 = affectations.get(p2);

        affectations.put(p1, chambre2);
        affectations.put(p2, chambre1);
    }

    /**
     * Retourne une copie de la carte des affectations courantes.
     *
     * @return une carte associant chaque personne à son nom de chambre
     */
    public Map<Personne, String> getAffectations() {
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

    /**
     * Retourne une représentation textuelle de l'affectation au format "Nom:Chambre".
     *
     * @return la chaîne décrivant l'attribution des chambres
     */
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
            for (Map.Entry<Personne, String> entree : affectations.entrySet()) {
                resultat.append(entree.getKey().getNom())
                        .append(":")
                        .append(entree.getValue())
                        .append("\n");
            }
        }
        return resultat.toString();
    }
}