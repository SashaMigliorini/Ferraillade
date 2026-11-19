package world;

import entity.Entity;
import entity.Player;
import entity.Progression;
import entity.TypeMonstre;
import input.KeyHandler;
import math.Vector2D;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du médiateur d'expérience : l'ennemi tué donne son expérience au joueur, pénalité d'écart comprise
 */
class MediateurExperienceTest {

    @Test
    @DisplayName("un ennemi tué donne son expérience au joueur")
    void ennemiDonneExperience() {
        Player joueur = nouveauJoueur();
        new MediateurExperience(joueur).recompenser(ennemi(75));
        assertEquals(75L, joueur.getProgression().getExperienceActuelle(), "expérience après un ennemi");
    }

    @Test
    @DisplayName("les gains s'additionnent et font monter de niveau")
    void gainsCumules() {
        Player joueur = nouveauJoueur();
        MediateurExperience mediateur = new MediateurExperience(joueur);
        long palier2 = Progression.experienceRequisePourNiveau(2);
        mediateur.recompenser(ennemi(palier2 - 1));
        assertEquals(1, joueur.getProgression().getNiveau(), "juste sous le palier");
        mediateur.recompenser(ennemi(1));
        assertEquals(2, joueur.getProgression().getNiveau(), "palier atteint");
        assertEquals(palier2, joueur.getProgression().getExperienceActuelle(), "expérience cumulée");
    }

    @Test
    @DisplayName("le joueur ne se rapporte rien à lui-même")
    void joueurNeRapporteRien() {
        Player joueur = nouveauJoueur();
        new MediateurExperience(joueur).recompenser(joueur);
        assertEquals(0L, joueur.getProgression().getExperienceActuelle(), "aucune expérience");
    }

    @Test
    @DisplayName("chaque espèce de monstre rapporte de l'expérience")
    void especesRapportent() {
        for (TypeMonstre type : TypeMonstre.values()) {
            assertTrue(type.getMultiplicateurExperience() > 0, type + " ne rapporte aucune expérience");
        }
    }

    @Test
    @DisplayName("un ennemi plus faible rapporte moins (pénalité d'écart)")
    void penaliteEcart() {
        Player joueur = nouveauJoueur();
        joueur.gagnerExperience(Progression.experienceRequisePourNiveau(3));
        assertEquals(3, joueur.getNiveau(), "joueur niveau 3");
        long avant = joueur.getProgression().getExperienceActuelle();
        new MediateurExperience(joueur).recompenser(ennemi(1000, 1));
        assertEquals(Math.round(1000 * 0.88 * 0.88), joueur.getProgression().getExperienceActuelle() - avant,
                "deux niveaux d'écart : × 0,88²");
    }

    private Player nouveauJoueur() {
        return new Player(new Vector2D(0, 0), new Vector2D(0, 0), 5.0, 10, new KeyHandler(), null);
    }

    /**
     * Ennemi minimal qui rapporte la quantité d'expérience donnée
     */
    private Entity ennemi(long experience) {
        return ennemi(experience, 1);
    }

    /**
     * Ennemi minimal du niveau donné qui rapporte la quantité d'expérience donnée (avant pénalité)
     */
    private Entity ennemi(long experience, int niveau) {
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

}
