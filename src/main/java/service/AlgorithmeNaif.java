//AlgorithmeNaif: Chaque personne recoit sa chambre libre, dans l'ordre crée
package service;

import model.*;

public class AlgorithmeNaif {
    public Affectation genererAffectation(Groupe groupe) {
        Affectation a = new Affectation(groupe);
        for (Personne p : groupe.getPersonnes()) {
            for (int i = 1; i <= groupe.getNombreChambres(); i++) {
                int chambre = p.getChambreAuRang(i);
                if (a.estChambreLibre(chambre)) {
                    a.attribuerChambre(p, chambre);
                    break;
                }
            }
        }
        return a;
    }
}