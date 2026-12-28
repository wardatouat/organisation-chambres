package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import model.Affectation;
import model.Groupe;
import model.Personne;

/**
 * Fournit les algorithmes de résolution automatique permettant de réduire
 * le nombre de personnes jalouses dans une affectation de chambres.
 */
public class OptimiseurChambres {

    /** Générateur de nombres aléatoires pour les tirages et redémarrages. */
    private final Random random;

    /** Nombre de redemarrages aleatoires utilise par defaut. */
    public static final int NB_REDEMARRAGES = 30;

    /**
     * Construit un nouvel optimiseur de chambres.
     */
    public OptimiseurChambres() {
        this.random = new Random();
    }

    /**
     * Implémente l'algorithme approximatif aléatoire présenté dans le sujet :
     * part de la solution naïve et effectue k tentatives d'échange entre une
     * personne p et un voisin q qu'elle n'aime pas, en conservant l'échange
     * uniquement s'il réduit strictement le coût.
     *
     * @param groupe le groupe de personnes et de chambres
     * @param k le nombre maximal d'itérations (tentatives d'échange)
     * @return la meilleure affectation trouvée après k itérations
     * @throws IllegalArgumentException si le groupe est nul ou k négatif
     */
    public Affectation resoudreAleatoire(Groupe groupe, int k) {
        if (groupe == null || k < 0) {
            throw new IllegalArgumentException("Groupe nul ou nombre d'itérations invalide.");
        }

        Affectation courante = new AlgorithmeNaif().genererAffectation(groupe);
        List<Personne> personnes = groupe.getPersonnes();

        if (personnes.size() < 2) {
            return courante;
        }

        int coutCourant = CalculJalousie.calculerCout(courante);

        for (int i = 0; i < k; i++) {
            if (coutCourant == 0) {
                break;
            }

            Personne p = personnes.get(random.nextInt(personnes.size()));
            List<Personne> voisins = new ArrayList<>(p.getRelations());

            if (voisins.isEmpty()) {
                continue;
            }

            Personne q = voisins.get(random.nextInt(voisins.size()));

            Affectation candidate = new Affectation(courante);
            candidate.echangerChambres(p, q);
            int nouveauCout = CalculJalousie.calculerCout(candidate);

            if (nouveauCout < coutCourant) {
                courante = candidate;
                coutCourant = nouveauCout;
            }
        }

        return courante;
    }

    /**
     * Algorithme d'optimisation amélioré (descente locale complète avec redémarrages
     * aléatoires) : explore systématiquement tous les échanges de paires possibles
     * jusqu'à atteindre un minimum local, puis répète l'opération depuis plusieurs
     * affectations initiales aléatoires pour éviter les minima locaux.
     *
     * @param groupe le groupe de personnes et de chambres
     * @param nbRedemarrages le nombre de points de départ aléatoires testés
     * @return la meilleure affectation trouvée sur l'ensemble des explorations
     * @throws IllegalArgumentException si le groupe est nul ou nbRedemarrages inférieur à 1
     */
    public Affectation optimiser(Groupe groupe, int nbRedemarrages) {
        if (groupe == null || nbRedemarrages < 1) {
            throw new IllegalArgumentException("Paramètres d'optimisation invalides.");
        }

        Affectation meilleureGlobale = new AlgorithmeNaif().genererAffectation(groupe);
        meilleureGlobale = descenteLocaleComplete(meilleureGlobale);
        int meilleurCoutGlobal = CalculJalousie.calculerCout(meilleureGlobale);

        if (meilleurCoutGlobal == 0 || groupe.getPersonnes().size() < 2) {
            return meilleureGlobale;
        }

        for (int essai = 0; essai < nbRedemarrages; essai++) {
            Affectation depart = genererAffectationAleatoire(groupe);
            Affectation locale = descenteLocaleComplete(depart);
            int coutLocal = CalculJalousie.calculerCout(locale);

            if (coutLocal < meilleurCoutGlobal) {
                meilleureGlobale = locale;
                meilleurCoutGlobal = coutLocal;
                if (meilleurCoutGlobal == 0) {
                    break;
                }
            }
        }

        return meilleureGlobale;
    }

    /**
     * Améliore une affectation donnée en testant toutes les paires de personnes (p, q)
     * et en appliquant le meilleur échange à chaque étape jusqu'à convergence.
     *
     * @param initiale l'affectation de départ
     * @return l'affectation localement optimale
     */
    private Affectation descenteLocaleComplete(Affectation initiale) {
        Affectation courante = new Affectation(initiale);
        List<Personne> personnes = courante.getGroupe().getPersonnes();
        int n = personnes.size();
        int coutCourant = CalculJalousie.calculerCout(courante);

        boolean amelioration = true;
        while (amelioration && coutCourant > 0) {
            amelioration = false;
            Personne meilleurP = null;
            Personne meilleurQ = null;
            int meilleurCoutVoisin = coutCourant;

            for (int i = 0; i < n - 1; i++) {
                for (int j = i + 1; j < n; j++) {
                    Personne p = personnes.get(i);
                    Personne q = personnes.get(j);

                    courante.echangerChambres(p, q);
                    int coutTest = CalculJalousie.calculerCout(courante);
                    courante.echangerChambres(p, q); // Annule l'échange de test

                    if (coutTest < meilleurCoutVoisin) {
                        meilleurCoutVoisin = coutTest;
                        meilleurP = p;
                        meilleurQ = q;
                    }
                }
            }

            if (meilleurP != null) {
                courante.echangerChambres(meilleurP, meilleurQ);
                coutCourant = meilleurCoutVoisin;
                amelioration = true;
            }
        }

        return courante;
    }

    /**
     * Génère une affectation bijective aléatoire valide pour un groupe donné.
     *
     * @param groupe le groupe concerné
     * @return une affectation aléatoire des chambres
     */
    private Affectation genererAffectationAleatoire(Groupe groupe) {
        List<Personne> personnes = groupe.getPersonnes();
        List<String> chambres = new ArrayList<>(groupe.getChambres());

        if (chambres.isEmpty()) {
            for (int i = 1; i <= personnes.size(); i++) {
                chambres.add(String.valueOf(i));
            }
        }

        Collections.shuffle(chambres, random);
        Affectation affectation = new Affectation(groupe);
        for (int i = 0; i < personnes.size(); i++) {
            affectation.attribuerChambre(personnes.get(i), chambres.get(i));
        }
        return affectation;
    }
}