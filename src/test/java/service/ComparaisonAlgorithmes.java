package service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import model.Groupe;
import model.Personne;

/**
 * Refait le tableau de comparaison du README : naif, algorithme du sujet et algorithme
 * ameliore, sur des groupes generes au hasard (toujours les memes grace a la graine).
 * Lancement : mvn test-compile puis
 * java -cp target/classes;target/test-classes service.ComparaisonAlgorithmes
 */
public class ComparaisonAlgorithmes {

    /** Nombre de groupes generes pour chaque taille. */
    private static final int NB_GROUPES = 5;
    /** Nombre moyen de relations par personne. */
    private static final double RELATIONS_PAR_PERSONNE = 4;
    /** Entre 0 et 1 : plus c'est grand, plus les personnes aiment les memes chambres. */
    private static final double RESSEMBLANCE = 0.7;
    /** Nombre d'echanges de l'algorithme du sujet. */
    private static final int K_SUJET = 10000;

    /**
     * Constructeur prive : la classe sert seulement a lancer la comparaison.
     */
    private ComparaisonAlgorithmes() {
    }

    /**
     * Affiche le nombre moyen de jaloux pour chaque algorithme.
     *
     * @param args non utilise
     */
    public static void main(String[] args) {
        int[] tailles = {12, 26, 50, 100};
        System.out.println("Personnes | Naif | Sujet | Ameliore");
        for (int n : tailles) {
            double naif = 0;
            double sujet = 0;
            double ameliore = 0;
            for (int graine = 1; graine <= NB_GROUPES; graine++) {
                Groupe groupe = creerGroupe(n, graine * 1000 + n);
                OptimiseurChambres optimiseur = new OptimiseurChambres();
                naif += CalculJalousie.calculerCout(new AlgorithmeNaif().genererAffectation(groupe));
                sujet += CalculJalousie.calculerCout(optimiseur.resoudreAleatoire(groupe, K_SUJET));
                ameliore += CalculJalousie.calculerCout(
                        optimiseur.optimiser(groupe, OptimiseurChambres.NB_REDEMARRAGES));
            }
            System.out.printf("%9d | %4.1f | %5.1f | %8.1f%n",
                    n, naif / NB_GROUPES, sujet / NB_GROUPES, ameliore / NB_GROUPES);
        }
    }

    /**
     * Cree un groupe au hasard : preferences assez proches entre les personnes
     * et relations "ne s'aiment pas" tirees au hasard.
     *
     * @param n le nombre de personnes et de chambres
     * @param graine la graine du hasard (meme graine = meme groupe)
     * @return le groupe
     */
    static Groupe creerGroupe(int n, long graine) {
        Random random = new Random(graine);
        Groupe groupe = new Groupe("Test");
        for (int c = 0; c < n; c++) {
            groupe.ajouterChambre("c" + c);
        }
        double[] noteCommune = new double[n];
        for (int c = 0; c < n; c++) {
            noteCommune[c] = random.nextDouble();
        }
        for (int p = 0; p < n; p++) {
            Personne personne = new Personne("P" + p);
            personne.definirPreferences(tirerPreferences(n, noteCommune, random));
            groupe.ajouterPersonne(personne);
        }
        ajouterRelations(groupe, random);
        return groupe;
    }

    /**
     * Tire les preferences d'une personne : chaque chambre recoit une note, melange de la
     * note commune a tout le groupe et d'une note personnelle, puis on trie par note.
     *
     * @param n le nombre de chambres
     * @param noteCommune la note commune de chaque chambre
     * @param random le generateur aleatoire
     * @return les preferences (chambre vers rang)
     */
    private static Map<String, Integer> tirerPreferences(int n, double[] noteCommune, Random random) {
        double[] note = new double[n];
        List<Integer> chambres = new ArrayList<>();
        for (int c = 0; c < n; c++) {
            note[c] = RESSEMBLANCE * noteCommune[c] + (1 - RESSEMBLANCE) * random.nextDouble();
            chambres.add(c);
        }
        chambres.sort((a, b) -> Double.compare(note[b], note[a]));
        Map<String, Integer> preferences = new HashMap<>();
        for (int rang = 0; rang < n; rang++) {
            preferences.put("c" + chambres.get(rang), rang + 1);
        }
        return preferences;
    }

    /**
     * Ajoute des relations "ne s'aiment pas" au hasard, sans doublon.
     *
     * @param groupe le groupe
     * @param random le generateur aleatoire
     */
    private static void ajouterRelations(Groupe groupe, Random random) {
        List<Personne> personnes = groupe.getPersonnes();
        int n = personnes.size();
        int nbRelations = (int) Math.round(n * RELATIONS_PAR_PERSONNE / 2);
        Set<Long> dejaVues = new HashSet<>();
        int essais = 0;
        while (dejaVues.size() < nbRelations && essais < 100000) {
            essais++;
            int a = random.nextInt(n);
            int b = random.nextInt(n);
            if (a != b && dejaVues.add((long) Math.min(a, b) * 100000 + Math.max(a, b))) {
                groupe.ajouterRelation(personnes.get(a), personnes.get(b));
            }
        }
    }
}
