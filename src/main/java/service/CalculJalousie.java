package service;

import model.Affectation;
import model.Personne;

/**
 * Fournit les méthodes utilitaires permettant d'évaluer le coût d'une affectation,
 * défini comme le nombre total de personnes jalouses dans le groupe.
 */
public class CalculJalousie {

    /**
     * Constructeur privé empêchant l'instanciation de cette classe utilitaire.
     */
    private CalculJalousie() {
    }

    /**
     * Détermine si une personne est jalouse dans une affectation donnée,
     * c'est-à-dire si au moins une personne qu'elle n'aime pas a obtenu
     * une chambre qu'elle préfère à la sienne.
     *
     * @param p la personne évaluée
     * @param a l'affectation courante des chambres
     * @return {@code true} si la personne est jalouse, {@code false} sinon
     * @throws IllegalArgumentException si la personne ou l'affectation est nulle
     */
    public static boolean estJalouse(Personne p, Affectation a) {
        if (p == null || a == null) {
            throw new IllegalArgumentException("Personne ou affectation invalide.");
        }

        String chambrePersonne = a.getChambre(p);
        if (chambrePersonne == null) {
            return false;
        }

        for (Personne autre : p.getRelations()) {
            String chambreAutre = a.getChambre(autre);
            if (chambreAutre != null && p.prefere(chambreAutre, chambrePersonne)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Calcule le coût total d'une affectation (nombre de personnes jalouses).
     * Une personne jalouse de plusieurs voisins ne compte que pour 1.
     *
     * @param a l'affectation à évaluer
     * @return le nombre de personnes jalouses dans le groupe
     * @throws IllegalArgumentException si l'affectation ou son groupe est nul
     */
    public static int calculerCout(Affectation a) {
        if (a == null || a.getGroupe() == null) {
            throw new IllegalArgumentException("Affectation ou groupe invalide.");
        }

        int compteur = 0;
        for (Personne p : a.getGroupe().getPersonnes()) {
            if (estJalouse(p, a)) {
                compteur++;
            }
        }
        return compteur;
    }
}