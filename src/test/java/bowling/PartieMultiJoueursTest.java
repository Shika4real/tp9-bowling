package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PartieMultiJoueursTest {

    private IPartieMultiJoueurs partie;

    @BeforeEach
    public void setup() {
        partie = new PartieMultiJoueurs();
    }

    @Test
    public void testScenarioCompletExemple() {
        String[] players = { "Pierre", "Paul" };

        // Démarrage
        assertEquals(
            "Prochain tir : joueur Pierre, tour n° 1, boule n° 1",
            partie.demarreNouvellePartie(players)
        );

        // Pierre : lance 5
        assertEquals(
            "Prochain tir : joueur Pierre, tour n° 1, boule n° 2",
            partie.enregistreLancer(5)
        );

        // Pierre : lance 3 → fin du frame
        assertEquals(
            "Prochain tir : joueur Paul, tour n° 1, boule n° 1",
            partie.enregistreLancer(3)
        );

        // Paul : strike
        assertEquals(
            "Prochain tir : joueur Pierre, tour n° 2, boule n° 1",
            partie.enregistreLancer(10)
        );

        // Pierre : lance 7
        assertEquals(
            "Prochain tir : joueur Pierre, tour n° 2, boule n° 2",
            partie.enregistreLancer(7)
        );

        // Pierre : lance 3 → spare
        assertEquals(
            "Prochain tir : joueur Paul, tour n° 2, boule n° 1",
            partie.enregistreLancer(3)
        );

        // Vérification des scores
        assertEquals(18, partie.scorePour("Pierre"));
        assertEquals(10, partie.scorePour("Paul"));
    }

    @Test
    public void testScorePourJoueurInconnu() {
        String[] players = { "A", "B" };
        partie.demarreNouvellePartie(players);

        Exception ex = assertThrows(
            IllegalArgumentException.class,
            () -> partie.scorePour("Jacques")
        );
        assertEquals("Joueur inconnu", ex.getMessage());
    }

    @Test
    public void testDemarrerAvecNomsInvalides() {
        assertThrows(IllegalArgumentException.class,
            () -> partie.demarreNouvellePartie(null));

        assertThrows(IllegalArgumentException.class,
            () -> partie.demarreNouvellePartie(new String[]{}));

        assertThrows(IllegalArgumentException.class,
            () -> partie.demarreNouvellePartie(new String[]{ "Pierre", "" }));
    }

    @Test
    public void testDemarrerAvecDoublons() {
        assertThrows(IllegalArgumentException.class,
            () -> partie.demarreNouvellePartie(new String[]{ "Pierre", "Pierre" }));
    }

    @Test
    public void testEnregistrerAvantDemarrage() {
        assertThrows(IllegalStateException.class,
            () -> partie.enregistreLancer(5));
    }

    @Test
    public void testRotationJoueursSimple() {
        String[] joueurs = { "A", "B", "C" };
        partie.demarreNouvellePartie(joueurs);

        // A lance 4
        assertEquals("Prochain tir : joueur A, tour n° 1, boule n° 2", partie.enregistreLancer(4));
        // A lance 3 → B joue
        assertEquals("Prochain tir : joueur B, tour n° 1, boule n° 1", partie.enregistreLancer(3));
        // B lance 10 → C joue
        assertEquals("Prochain tir : joueur C, tour n° 1, boule n° 1", partie.enregistreLancer(10));
    }

    @Test
    public void testFinDePartieRenvoiePartieTerminee() {
        String[] j = { "A" };
        partie.demarreNouvellePartie(j);

        // On remplit une partie complète de 10 frames pour 1 joueur :
        // Seule règle : terminer les frames. Peu importe le score exact.
        for (int frame = 0; frame < 9; frame++) {
            partie.enregistreLancer(0);
            partie.enregistreLancer(0);
        }

        // Frame 10 : 2 lancers classiques
        partie.enregistreLancer(0);
        partie.enregistreLancer(0);

        // Partie terminée
        assertEquals("Partie terminée", partie.enregistreLancer(0));
    }
}
