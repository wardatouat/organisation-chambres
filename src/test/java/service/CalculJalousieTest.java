package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import model.Affectation;
import model.Groupe;
import model.Personne;

/**
 * Tests du calcul de jalousie.
 */
class CalculJalousieTest {

    /**
     * Cree le groupe de l'exemple du sujet.
     *
     * @return le groupe
     */
    static Groupe creerExemple() {
        Groupe groupe = new Groupe("Exemple");
        String[] noms = {"A", "B", "C", "D"};
        String[][] prefs = {
            {"c1", "c2", "c3", "c4"},
            {"c1", "c3", "c2", "c4"},
            {"c3", "c2", "c1", "c4"},
            {"c1", "c4", "c2", "c3"}
        };
        for (int i = 0; i < 4; i++) {
            groupe.ajouterChambre("c" + (i + 1));
        }
        for (int i = 0; i < 4; i++) {
            Personne p = new Personne(noms[i]);
            Map<String, Integer> map = new HashMap<>();
            for (int j = 0; j < 4; j++) {
                map.put(prefs[i][j], j + 1);
            }
            p.definirPreferences(map);
            groupe.ajouterPersonne(p);
        }
        groupe.ajouterRelation(groupe.trouverPersonne("A"), groupe.trouverPersonne("B"));
        groupe.ajouterRelation(groupe.trouverPersonne("B"), groupe.trouverPersonne("C"));
        groupe.ajouterRelation(groupe.trouverPersonne("B"), groupe.trouverPersonne("D"));
        return groupe;
    }

    /**
     * L'affectation naive du sujet coute 2.
     */
    @Test
    void coutSolutionNaive() {
        Affectation a = new AlgorithmeNaif().genererAffectation(creerExemple());
        assertEquals(2, CalculJalousie.calculerCout(a));
    }

    /**
     * B est jaloux de A dans la solution naive, A ne l'est pas.
     */
    @Test
    void personneJalouse() {
        Groupe groupe = creerExemple();
        Affectation a = new AlgorithmeNaif().genererAffectation(groupe);
        assertTrue(CalculJalousie.estJalouse(groupe.trouverPersonne("B"), a));
        assertFalse(CalculJalousie.estJalouse(groupe.trouverPersonne("A"), a));
    }

    /**
     * Echanger B et C fait passer le cout a 1.
     */
    @Test
    void coutApresEchange() {
        Groupe groupe = creerExemple();
        Affectation a = new AlgorithmeNaif().genererAffectation(groupe);
        a.echangerChambres(groupe.trouverPersonne("B"), groupe.trouverPersonne("C"));
        assertEquals(1, CalculJalousie.calculerCout(a));
    }
}
