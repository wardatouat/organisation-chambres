package service;

import model.Affectation;
import model.Personne;

//calcule le nombre de personnes jalouses d'une affectation
public class CalculJalousie {
    // retorune un boolean true si la personne prefere la chambre d'une autre
    // personne qu'elle n'aime pas
    public static boolean estJalouse(Personne p, Affectation a) {
        for (Personne autre : p.getRelations()) {
            if (p.prefere(a.getChambre(autre), a.getChambre(p))) {
                return true;
            }
        }
        return false;

    }

    // retourne le nombre de personnes jalouses avec un compteur de cout
    public static int calculerCout(Affectation a) {
        int compteur = 0;
        for (Personne p : a.getGroupe().getPersonnes()) {
            if (estJalouse(p, a)) {
                ++compteur;
            }
        }
        return compteur;
    }
}