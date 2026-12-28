package service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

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
    /** Nombre d'echanges testes par recuit, pour chaque personne du groupe. */
    private static final int ITERATIONS_PAR_PERSONNE = 5000;
    /** Duree maximale de la resolution automatique, en millisecondes. */
    private static final long DUREE_MAX = 3000;
    /** On s'arrete apres ce nombre de recuits de suite sans amelioration. */
    private static final int ESSAIS_SANS_PROGRES = 5;
    /** Temperature au debut du recuit : on accepte souvent un echange qui degrade. */
    private static final double TEMPERATURE_DEBUT = 1.0;
    /** Temperature a la fin du recuit : on n'accepte presque plus d'echange qui degrade. */
    private static final double TEMPERATURE_FIN = 0.03;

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
        for (int i = 0; i < k && coutCourant > 0; i++) {
            Affectation candidate = echangerAvecVoisin(courante, personnes);
            if (candidate == null) {
                continue;
            }
            int nouveauCout = CalculJalousie.calculerCout(candidate);
            if (nouveauCout < coutCourant) {
                courante = candidate;
                coutCourant = nouveauCout;
            }
        }
        return courante;
    }

    /**
     * Choisit au hasard une personne p et un voisin q de p, puis échange leurs chambres
     * dans une copie de l'affectation.
     *
     * @param courante l'affectation actuelle
     * @param personnes les personnes du groupe
     * @return la copie après l'échange, ou null si p n'a aucun voisin
     */
    private Affectation echangerAvecVoisin(Affectation courante, List<Personne> personnes) {
        Personne p = personnes.get(random.nextInt(personnes.size()));
        List<Personne> voisins = new ArrayList<>(p.getRelations());
        if (voisins.isEmpty()) {
            return null;
        }
        Personne q = voisins.get(random.nextInt(voisins.size()));
        Affectation candidate = new Affectation(courante);
        candidate.echangerChambres(p, q);
        return candidate;
    }

    /**
     * Algorithme amélioré (recuit simulé) : comme dans l'algorithme du sujet, on échange
     * les chambres de deux personnes au hasard, mais on garde aussi parfois un échange qui
     * augmente le coût, de moins en moins souvent, pour ne pas rester bloqué.
     * Chaque recuit repart de la meilleure affectation trouvée jusque-là.
     *
     * @param groupe le groupe de personnes et de chambres
     * @param nbRedemarrages le nombre maximal de recuits lancés
     * @return la meilleure affectation trouvée
     * @throws IllegalArgumentException si le groupe est nul ou nbRedemarrages inférieur à 1
     */
    public Affectation optimiser(Groupe groupe, int nbRedemarrages) {
        if (groupe == null || nbRedemarrages < 1) {
            throw new IllegalArgumentException("Paramètres d'optimisation invalides.");
        }
        long debut = System.currentTimeMillis();
        Affectation meilleure = new AlgorithmeNaif().genererAffectation(groupe);
        int meilleurCout = CalculJalousie.calculerCout(meilleure);
        int sansProgres = 0;
        for (int essai = 0; essai < nbRedemarrages && meilleurCout > 0; essai++) {
            if (sansProgres >= ESSAIS_SANS_PROGRES || System.currentTimeMillis() - debut > DUREE_MAX) {
                break;
            }
            Affectation resultat = recuit(groupe, meilleure);
            int cout = CalculJalousie.calculerCout(resultat);
            if (cout < meilleurCout) {
                meilleure = resultat;
                meilleurCout = cout;
                sansProgres = 0;
            } else {
                sansProgres++;
            }
        }
        return meilleure;
    }

    /**
     * Un recuit simulé à partir d'une affectation de départ.
     *
     * @param groupe le groupe (au moins une personne)
     * @param depart l'affectation de départ
     * @return la meilleure affectation rencontrée pendant le recuit
     */
    private Affectation recuit(Groupe groupe, Affectation depart) {
        List<Personne> personnes = groupe.getPersonnes();
        int n = personnes.size();
        int nbIterations = ITERATIONS_PAR_PERSONNE * n;
        Affectation courante = new Affectation(depart);
        Affectation meilleure = depart;
        int cout = CalculJalousie.calculerCout(courante);
        int meilleurCout = cout;
        double temperature = TEMPERATURE_DEBUT;
        double facteur = Math.pow(TEMPERATURE_FIN / TEMPERATURE_DEBUT, 1.0 / nbIterations);

        for (int i = 0; i < nbIterations && meilleurCout > 0; i++) {
            Personne p = personnes.get(random.nextInt(n));
            Personne q = personnes.get(random.nextInt(n));
            if (p != q) {
                int variation = variationCout(courante, p, q);
                if (accepter(variation, temperature)) {
                    courante.echangerChambres(p, q);
                    cout += variation;
                    if (cout < meilleurCout) {
                        meilleurCout = cout;
                        meilleure = new Affectation(courante);
                    }
                }
            }
            temperature *= facteur;
        }
        return meilleure;
    }

    /**
     * Dit si on garde un échange : toujours s'il n'augmente pas le coût, sinon avec une
     * probabilité qui baisse quand la température baisse.
     *
     * @param variation la variation du nombre de jaloux
     * @param temperature la température actuelle
     * @return true si on garde l'échange
     */
    private boolean accepter(int variation, double temperature) {
        return variation <= 0 || random.nextDouble() < Math.exp(-variation / temperature);
    }

    /**
     * Calcule la variation du coût si on échange p et q, sans recompter tout le groupe :
     * seules p, q et les personnes qui les détestent peuvent changer d'état.
     *
     * @param a l'affectation actuelle (elle est remise dans son état d'origine)
     * @param p la première personne
     * @param q la seconde personne
     * @return la variation du nombre de personnes jalouses
     */
    private int variationCout(Affectation a, Personne p, Personne q) {
        Set<Personne> touchees = new HashSet<>(p.getRelations());
        touchees.addAll(q.getRelations());
        touchees.add(p);
        touchees.add(q);
        int avant = compterJaloux(touchees, a);
        a.echangerChambres(p, q);
        int apres = compterJaloux(touchees, a);
        a.echangerChambres(p, q);
        return apres - avant;
    }

    /**
     * Compte les personnes jalouses parmi un ensemble de personnes.
     *
     * @param personnes les personnes à vérifier
     * @param a l'affectation
     * @return le nombre de personnes jalouses
     */
    private int compterJaloux(Set<Personne> personnes, Affectation a) {
        int total = 0;
        for (Personne p : personnes) {
            if (CalculJalousie.estJalouse(p, a)) {
                total++;
            }
        }
        return total;
    }
}
