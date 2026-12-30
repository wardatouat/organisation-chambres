package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import model.Groupe;

/**
 * Tests de la lecture de fichier.
 */
class GestionFichierTest {

    /**
     * Ecrit un fichier temporaire.
     *
     * @param contenu le contenu
     * @return le chemin du fichier
     * @throws IOException si l'ecriture echoue
     */
    private String creerFichier(String contenu) throws IOException {
        Path fichier = Files.createTempFile("groupe", ".txt");
        Files.writeString(fichier, contenu);
        fichier.toFile().deleteOnExit();
        return fichier.toString();
    }

    /**
     * Un fichier correct est bien lu.
     *
     * @throws IOException si la lecture echoue
     */
    @Test
    void fichierCorrect() throws IOException {
        String chemin = creerFichier("personne(A).\npersonne(B).\nchambre(c1).\nchambre(c2).\n"
                + "deteste(A,B).\npreferences(A,c1,c2).\npreferences(B,c2,c1).\n");
        Groupe groupe = new GestionFichier().charger(chemin);
        assertEquals(2, groupe.getPersonnes().size());
        assertTrue(groupe.trouverPersonne("A").getRelations().contains(groupe.trouverPersonne("B")));
    }

    /**
     * Un fichier qui n'existe pas lance FileNotFoundException.
     */
    @Test
    void fichierInexistant() {
        assertThrows(FileNotFoundException.class,
                () -> new GestionFichier().charger("fichier_qui_nexiste_pas.txt"));
    }

    /**
     * Une chambre avant une personne donne une erreur avec le numero de ligne.
     *
     * @throws IOException si l'ecriture echoue
     */
    @Test
    void ordreNonRespecte() throws IOException {
        String chemin = creerFichier("personne(A).\nchambre(c1).\npersonne(B).\n");
        IOException e = assertThrows(IOException.class, () -> new GestionFichier().charger(chemin));
        assertTrue(e.getMessage().startsWith("Ligne 3"));
    }

    /**
     * deteste(A,B) puis deteste(B,A) est un doublon.
     *
     * @throws IOException si l'ecriture echoue
     */
    @Test
    void relationEnDouble() throws IOException {
        String chemin = creerFichier("personne(A).\npersonne(B).\nchambre(c1).\nchambre(c2).\n"
                + "deteste(A,B).\ndeteste(B,A).\n");
        IOException e = assertThrows(IOException.class, () -> new GestionFichier().charger(chemin));
        assertTrue(e.getMessage().startsWith("Ligne 6"));
    }

    /**
     * Il faut autant de personnes que de chambres.
     *
     * @throws IOException si l'ecriture echoue
     */
    @Test
    void pasAssezDeChambres() throws IOException {
        String chemin = creerFichier("personne(A).\npersonne(B).\nchambre(c1).\n");
        assertThrows(IOException.class, () -> new GestionFichier().charger(chemin));
    }

    /**
     * Plus de chambres que de personnes : l'erreur donne la ligne de la premiere preference.
     *
     * @throws IOException si l'ecriture echoue
     */
    @Test
    void autantDeChambresQueDePersonnes() throws IOException {
        String chemin = creerFichier("personne(A).\npersonne(B).\nchambre(c1).\nchambre(c2).\nchambre(c3).\n"
                + "preferences(A,c1,c2,c3).\n");
        IOException e = assertThrows(IOException.class, () -> new GestionFichier().charger(chemin));
        assertTrue(e.getMessage().startsWith("Ligne 6"));
    }

    /**
     * Des preferences manquantes sont signalees avec un numero de ligne.
     *
     * @throws IOException si l'ecriture echoue
     */
    @Test
    void preferencesManquantesAvecLigne() throws IOException {
        String chemin = creerFichier("personne(A).\npersonne(B).\nchambre(c1).\nchambre(c2).\n"
                + "preferences(A,c1,c2).\n");
        IOException e = assertThrows(IOException.class, () -> new GestionFichier().charger(chemin));
        assertTrue(e.getMessage().startsWith("Ligne 5") && e.getMessage().contains("B"));
    }

    /**
     * Le caractere invisible ajoute par certains editeurs au debut du fichier est accepte.
     *
     * @throws IOException si la lecture echoue
     */
    @Test
    void caractereInvisibleAccepte() throws IOException {
        String chemin = creerFichier("\uFEFFpersonne(A).\nchambre(c1).\npreferences(A,c1).\n");
        assertEquals(1, new GestionFichier().charger(chemin).getPersonnes().size());
    }

    /**
     * Une virgule en trop donne un mauvais nombre de parametres.
     *
     * @throws IOException si l'ecriture echoue
     */
    @Test
    void virguleEnTropRefusee() throws IOException {
        String chemin = creerFichier("personne(A).\npersonne(B).\nchambre(c1).\nchambre(c2).\n"
                + "deteste(A,B,).\n");
        IOException e = assertThrows(IOException.class, () -> new GestionFichier().charger(chemin));
        assertTrue(e.getMessage().startsWith("Ligne 5"));
    }
}
