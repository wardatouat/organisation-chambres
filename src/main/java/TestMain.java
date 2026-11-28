import java.util.HashMap;
import model.Personne;

public class TestMain {
    public static void main(String[] args) {
        // Création de personnes
        Personne personne1 = new Personne("Alice", "Dupont", 30);
        Personne personne2 = new Personne("Bob", "Martin", 25);
        Personne personne3 = new Personne("Charlie", "Durand", 28);

        // Ajout de relations
        personne1.ajouterRelation(personne2);
        personne1.ajouterRelation(personne3);

        // Ajout de préférences
        personne1.ajouterPreference(2, 5); // Bob a un niveau de jalousie de 5
        personne1.ajouterPreference(3, 3); // Charlie a un niveau de jalousie de 3

        // Affichage des informations
        System.out.println("Nom: " + personne1.getNom());
        System.out.println("Relations: ");
        for (Personne relation : personne1.getRelations()) {
            System.out.println("- " + relation.getNom());
        }
        System.out.println("Préférences: ");
        for (HashMap.Entry<Integer, Integer> entry : personne1.getPreferences().entrySet()) {
            System.out.println("- ID: " + entry.getKey() + ", Niveau de jalousie: " + entry.getValue());
        }
    }
}
