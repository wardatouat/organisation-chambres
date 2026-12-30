package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import model.Affectation;
import model.Groupe;

/**
 * Tests des algorithmes de resolution.
 */
class OptimiseurChambresTest {

    /**
     * L'algorithme du sujet ne fait jamais pire que la solution naive.
     */
    @Test
    void aleatoirePasPireQueNaif() {
        Groupe groupe = CalculJalousieTest.creerExemple();
        Affectation a = new OptimiseurChambres().resoudreAleatoire(groupe, 100);
        assertTrue(CalculJalousie.calculerCout(a) <= 2);
    }

    /**
     * L'algorithme ameliore trouve le cout minimal 1 sur l'exemple.
     */
    @Test
    void optimiserTrouveLeMinimum() {
        Groupe groupe = CalculJalousieTest.creerExemple();
        Affectation a = new OptimiseurChambres().optimiser(groupe, 30);
        assertEquals(1, CalculJalousie.calculerCout(a));
    }

    /**
     * Chaque personne a une chambre differente.
     */
    @Test
    void affectationValide() {
        Groupe groupe = CalculJalousieTest.creerExemple();
        Affectation a = new OptimiseurChambres().optimiser(groupe, 30);
        assertEquals(4, a.getAffectations().size());
        assertEquals(4, new java.util.HashSet<>(a.getAffectations().values()).size());
    }

    /**
     * L'algorithme ameliore ne fait jamais pire que la solution naive.
     */
    @Test
    void optimiserPasPireQueNaif() {
        Groupe groupe = CalculJalousieTest.creerExemple();
        int naif = CalculJalousie.calculerCout(new AlgorithmeNaif().genererAffectation(groupe));
        Affectation a = new OptimiseurChambres().optimiser(groupe, 5);
        assertTrue(CalculJalousie.calculerCout(a) <= naif);
    }

    /**
     * Meme pour un grand groupe, la resolution automatique s'arrete au bout de quelques secondes.
     */
    @Test
    void optimiserRespecteLaDuree() {
        Groupe groupe = ComparaisonAlgorithmes.creerGroupe(300, 1);
        long debut = System.currentTimeMillis();
        new OptimiseurChambres().optimiser(groupe, OptimiseurChambres.NB_REDEMARRAGES);
        assertTrue(System.currentTimeMillis() - debut < 8000);
    }
}
