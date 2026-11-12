package ui;

import java.util.InputMismatchException;
import java.util.Scanner;
import model.*;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class Menu {
    private Scanner sc;
    private Groupe groupe;
    private Affectation affectation;
    public Menu(){
        this.sc = new Scanner(System.in);
    }
    public void lancerMenu(){
        int n=0;
        while(n<1 || n>26){
            try{
                System.out.println("Nombre de personnes?(de 1 a 26) entrez: ");
                n=sc.nextInt();
            } catch(InputMismatchException e){
                System.err.println("veuillez entrez un entier entre 1 et 26");
            }
            sc.nextLine();
        }
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        this.groupe = new Groupe("groupe");
        for(int i = 0; i < n; i++) {
            groupe.ajouterPersonne(new Personne(alphabet.substring(i, i + 1)));
        }

    gererConfiguration();
    gererAffectation();
    }
    private void afficherMenuPrincipal(){
    System.out.println("Choisissez 1 ou 2 ou 3");
    System.out.println("1 Ajoutez une relation entre deux personnes");
    System.out.println("2 Ajoutez la preference d'une personne");
    System.out.println("3 Fin");
    }
    private void gererConfiguration(){
        boolean fini = false;
        while(!fini){
                afficherMenuPrincipal();
                int res = sc.nextInt();
                sc.nextLine(); // vider le tampon, necessaire pour la classe scanner
            if (res == 1){
                saisirRelation();
            }
            else if (res ==2){
                saisirPreferences();
            }
            else if(res == 3) {
                fini = terminerConfiguration();
            } else {
                System.out.println("Choix incorrect, entrez un nombre unique 1, 2 ou 3");
            }
        }
    }
    private void saisirRelation(){
        System.out.println("1re personne");
        Personne p1 = groupe.trouverPersonne(sc.nextLine().trim());
        System.out.println("2eme personne");
        Personne p2 = groupe.trouverPersonne(sc.nextLine().trim());
        try{
            groupe.ajouterRelation(p1, p2);
        } catch(IllegalArgumentException e){
            System.err.println("relation impossible");
        }
    }
    private void saisirPreferences(){
        System.out.println("Votre nom:");
        Personne p= groupe.trouverPersonne(sc.nextLine().trim());
        if(p == null){
            System.out.println("cette personne n'existe pas");
            return; // sortir
        }
        System.out.println("Entrez le numero des chambres la plus voulu au moins, suivi d'un espace");
        Map<Integer, Integer> preferences = new HashMap<>(); // diamond operator
        for(int i=1; i<= groupe.getNombreChambres(); i++){
            int chambre = sc.nextInt();
            preferences.put(chambre, i);
        }
        sc.nextLine();//vider le tampon
        try{
            p.definirPreferences(preferences);
        } catch(IllegalArgumentException e){
            System.err.println("chaque numero de chambre peut occurer jusqu'a ce nombre de fois: " + groupe.getNombreChambres());
        }
    }
    private boolean terminerConfiguration(){
        List<Personne> incompletes = new ArrayList<>(groupe.verifierPreferences());
        boolean rep = incompletes.isEmpty();
        if(!rep){
            System.out.println("Les preferences sont incorrectes pour les personnes: " +incompletes);
        }
        return rep;
    }
    private void gererAffectation(){
        //TODO
    }
}
