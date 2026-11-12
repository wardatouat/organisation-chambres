package ui;

import java.util.InputMismatchException;
import java.util.Scanner;
import model.*;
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
    }
}
