package world;

import entity.Entity;
import entity.Player;
import entity.Progression;
import entity.TypeMonstre;
import input.KeyHandler;
import math.Vector2D;

import java.awt.Graphics2D;

/**
 * Tests du médiateur d'expérience (sans bibliothèque externe, même principe que ProgressionTest).
 * <pre>
 * javac -d out -cp out $(find test -name "*.java") && java -cp out world.MediateurExperienceTest
 * </pre>
 */
public class MediateurExperienceTest {
    private static int reussis = 0;
    private static int echoues = 0;

    public static void main(String[] args) {
        lancer("un ennemi tué donne son expérience au joueur", MediateurExperienceTest::ennemiDonneExperience);
        lancer("les gains s'additionnent et font monter de niveau", MediateurExperienceTest::gainsCumules);
        lancer("le joueur ne se rapporte rien à lui-même", MediateurExperienceTest::joueurNeRapporteRien);
        lancer("un ennemi plus faible rapporte moins (pénalité d'écart)", MediateurExperienceTest::penaliteEcart);
        lancer("chaque espèce de monstre rapporte de l'expérience", MediateurExperienceTest::especesRapportent);

        System.out.println();
        System.out.println(reussis + " réussi(s), " + echoues + " échoué(s)");
        if (echoues > 0) {
            System.exit(1);
        }
    }

    private static void ennemiDonneExperience() {
        Player joueur = nouveauJoueur();
        new MediateurExperience(joueur).recompenser(ennemi(75));
        egal(75L, joueur.getProgression().getExperienceActuelle(), "expérience après un ennemi");
    }

    private static void gainsCumules() {
        Player joueur = nouveauJoueur();
        MediateurExperience mediateur = new MediateurExperience(joueur);
        long palier2 = Progression.experienceRequisePourNiveau(2);
        mediateur.recompenser(ennemi(palier2 - 1));
        egal(1, joueur.getProgression().getNiveau(), "juste sous le palier");
        mediateur.recompenser(ennemi(1));
        egal(2, joueur.getProgression().getNiveau(), "palier atteint");
        egal(palier2, joueur.getProgression().getExperienceActuelle(), "expérience cumulée");
    }

    private static void joueurNeRapporteRien() {
        Player joueur = nouveauJoueur();
        new MediateurExperience(joueur).recompenser(joueur);
        egal(0L, joueur.getProgression().getExperienceActuelle(), "aucune expérience");
    }

    private static void especesRapportent() {
        for (TypeMonstre type : TypeMonstre.values()) {
            if (type.getMultiplicateurExperience() <= 0) {
                throw new AssertionError(type + " ne rapporte aucune expérience");
            }
        }
    }

    private static void penaliteEcart() {
        Player joueur = nouveauJoueur();
        joueur.gagnerExperience(Progression.experienceRequisePourNiveau(3));
        egal(3, joueur.getNiveau(), "joueur niveau 3");
        long avant = joueur.getProgression().getExperienceActuelle();
        new MediateurExperience(joueur).recompenser(ennemi(1000, 1));
        egal(Math.round(1000 * 0.88 * 0.88), joueur.getProgression().getExperienceActuelle() - avant,
                "deux niveaux d'écart : × 0,88²");
    }

    private static Player nouveauJoueur() {
        return new Player(new Vector2D(0, 0), new Vector2D(0, 0), 5.0, 10, new KeyHandler(), null);
    }

    /**
     * Ennemi minimal qui rapporte la quantité d'expérience donnée
     */
    private static Entity ennemi(long experience) {
        return ennemi(experience, 1);
    }

    /**
     * Ennemi minimal du niveau donné qui rapporte la quantité d'expérience donnée (avant pénalité)
     */
    private static Entity ennemi(long experience, int niveau) {
        return new Entity(new Vector2D(0, 0), new Vector2D(0, 0), 1.0, 1) {
            @Override
            public int getNiveau() {
                return niveau;
            }

            @Override
            public long getExperienceDonnee() {
                return experience;
            }

            @Override
            public void update() {
            }

            @Override
            public void render(Graphics2D g2) {
            }
        };
    }

    private static void lancer(String nom, Runnable test) {
        try {
            test.run();
            reussis++;
            System.out.println("OK     " + nom);
        } catch (AssertionError | RuntimeException e) {
            echoues++;
            System.out.println("ECHEC  " + nom + " : " + e.getMessage());
        }
    }

    private static void egal(Object attendu, Object obtenu, String message) {
        if (!attendu.equals(obtenu)) {
            throw new AssertionError(message + " : attendu " + attendu + ", obtenu " + obtenu);
        }
    }
}
