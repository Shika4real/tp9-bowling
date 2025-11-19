package bowling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PartieMultiJoueurs implements IPartieMultiJoueurs {

    private static final String PROCHAIN_TIR_FORMAT = "Prochain tir : joueur %s, tour n° %d, boule n° %d";

    private List<String> joueurs = new ArrayList<>();
    private Map<String, Joueur> etats = new HashMap<>();
    private int indexCourant = 0;
    private boolean demarree = false;

    private static class Joueur {
        Tour[] frames = new Tour[10];
        int frameIndex = 0; // index du frame courant (0-9)

        Joueur() {
            // Créer les 9 premiers frames liés
            Tour precedent = null;
            for (int i = 8; i >= 0; i--) {
                frames[i] = new Tour(i + 1, precedent);
                precedent = frames[i];
            }
            // Frame 10 spécial
            frames[9] = new Frame10(precedent);
        }

        boolean estTermine() {
            return frameIndex > 9;
        }

        Tour getFrameCourant() {
            if (frameIndex <= 9) {
                return frames[frameIndex];
            }
            return null;
        }

        void avanceFrame() {
            frameIndex++;
        }

        int getScore() {
            return frames[0].scoreCumule();
        }
    }

    // Frame 10 qui accepte jusqu'à 3 boules en cas de strike/spare
    private static class Frame10 extends Tour {
        private int l1 = -1, l2 = -1, l3 = -1;
        private int nbBoules = 0;

        Frame10(Tour suivant) {
            super(10, suivant);
        }

        @Override
        public void enregistreLancer(int combien) {
            if (combien < 0 || combien > 10) {
                throw new IllegalArgumentException("Valeur invalide");
            }
            if (nbBoules == 0) {
                l1 = combien;
                nbBoules = 1;
            } else if (nbBoules == 1) {
                if (l1 == 10) {
                    l2 = combien;
                } else if (l1 + combien > 10) {
                    throw new IllegalArgumentException("Dépassement de 10 points");
                } else {
                    l2 = combien;
                }
                nbBoules = 2;
            } else if (nbBoules == 2) {
                if (l1 == 10 || (l1 + l2 == 10)) {
                    l3 = combien;
                    nbBoules = 3;
                } else {
                    throw new IllegalStateException("Pas de 3e boule");
                }
            } else {
                throw new IllegalStateException("Frame 10 terminé");
            }
        }

        @Override
        public int getBoulesLancees() {
            return nbBoules;
        }

        @Override
        public boolean estTermine() {
            if (nbBoules == 0) return false;
            if (l1 == 10) return nbBoules == 3;
            if (l1 + l2 == 10) return nbBoules == 3;
            return nbBoules == 2;
        }

        @Override
        public int scoreCumule() {
            int score = 0;
            if (l1 >= 0) score += l1;
            if (l2 >= 0) score += l2;
            if (l3 >= 0) score += l3;
            return score + suivant.scoreCumule();
        }
    }

    @Override
    public String demarreNouvellePartie(String[] nomsJoueurs) {
        if (nomsJoueurs == null || nomsJoueurs.length == 0) {
            throw new IllegalArgumentException("Au moins un joueur requis");
        }

        joueurs.clear();
        etats.clear();
        Set<String> verif = new HashSet<>();

        for (String nom : nomsJoueurs) {
            if (nom == null || nom.trim().isEmpty()) {
                throw new IllegalArgumentException("Nom invalide");
            }
            if (!verif.add(nom)) {
                throw new IllegalArgumentException("Doublons");
            }
            joueurs.add(nom);
            etats.put(nom, new Joueur());
        }

        indexCourant = 0;
        demarree = true;

        Joueur j = etats.get(joueurs.get(0));
        return formatProchainTir(joueurs.get(0), j.getFrameCourant());
    }

    @Override
    public String enregistreLancer(int quilles) {
        if (!demarree) {
            throw new IllegalStateException("Partie non démarrée");
        }

        // Vérifier si tous les joueurs sont terminés
        if (tousTermines()) {
            return "Partie terminée";
        }

        String joueurActuel = joueurs.get(indexCourant);
        Joueur j = etats.get(joueurActuel);

        // Enregistrer le lancer
        Tour frame = j.getFrameCourant();
        frame.enregistreLancer(quilles);

        // Si le frame est terminé, passer au suivant
        if (frame.estTermine()) {
            j.avanceFrame();
        }

        // Passer au joueur suivant
        avancerJoueur();

        if (tousTermines()) {
            return "Partie terminée";
        }

        joueurActuel = joueurs.get(indexCourant);
        j = etats.get(joueurActuel);
        return formatProchainTir(joueurActuel, j.getFrameCourant());
    }

    @Override
    public int scorePour(String joueur) {
        if (!etats.containsKey(joueur)) {
            throw new IllegalArgumentException("Joueur inconnu");
        }
        return etats.get(joueur).getScore();
    }

    private boolean tousTermines() {
        for (Joueur j : etats.values()) {
            if (!j.estTermine()) {
                return false;
            }
        }
        return true;
    }

    private void avancerJoueur() {
        int tentatives = 0;
        do {
            indexCourant = (indexCourant + 1) % joueurs.size();
            tentatives++;
        } while (etats.get(joueurs.get(indexCourant)).estTermine() && tentatives < joueurs.size() + 1);
    }

    private String formatProchainTir(String nomJoueur, Tour frame) {
        int numFrame = frame.getNumero();
        int numBoule = frame.getBoulesLancees() + 1;
        return String.format(PROCHAIN_TIR_FORMAT, nomJoueur, numFrame, numBoule);
    }
}