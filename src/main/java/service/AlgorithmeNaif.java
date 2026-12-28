package service;

import model.Affectation;
import model.Groupe;
import model.Personne;

/**
 * Implémente l'algorithme de construction naïve décrit dans le sujet :
 * chaque personne reçoit, dans l'ordre du groupe, sa chambre préférée encore libre.
 */
public class AlgorithmeNaif {

    /**
     * Cree l'algorithme naif.
     */
    public AlgorithmeNaif() {
    }

    /**
     * Génère une affectation initiale de manière gloutonne (sans tenir compte des relations).
     *
     * @param groupe le groupe contenant les personnes, les chambres et les préférences
     * @return l'affectation initiale générée
     */
    public Affectation genererAffectation(Groupe groupe) {
        Affectation a = new Affectation(groupe);
        for (Personne p : groupe.getPersonnes()) {
            for (int i = 1; i <= groupe.getNombreChambres(); i++) {
                String chambre = p.getChambreAuRang(i);
                if (a.estChambreLibre(chambre)) {
                    a.attribuerChambre(p, chambre);
                    break;
                }
            }
        }
        return a;
    }
}