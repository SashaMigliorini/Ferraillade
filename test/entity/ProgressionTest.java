package entity;

import input.KeyHandler;
import math.Vector2D;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests de la progression façon Borderlands 2 : expérience, niveaux, OP, statistiques et pénalités d'écart de niveau
 */
class ProgressionTest {
    private static final int PV_BASE = 10;
    private static final int MELEE_BASE = 1;
    private static final double TOLERANCE = 1e-9;

    // ---------- Expérience et niveaux ----------

    @Test
    @DisplayName("palier d'expérience : formule 60·n^2,8 − 60")
    void palierExperience() {
        assertEquals(0L, Progression.experienceRequisePourNiveau(1), "niveau 1");
        assertEquals((long) Math.floor(60 * Math.pow(2, 2.8) - 60), Progression.experienceRequisePourNiveau(2), "niveau 2");
        assertEquals((long) Math.floor(60 * Math.pow(80, 2.8) - 60), Progression.experienceRequisePourNiveau(80), "niveau 80");
    }

    @Test
    @DisplayName("montée progressive du niveau 1 au niveau 80")
    void monteeJusquAuNiveau80() {
        Progression progression = nouvelleProgression();
        for (int niveauVise = 2; niveauVise <= 80; niveauVise++) {
            long manquant = Progression.experienceRequisePourNiveau(niveauVise) - progression.getExperienceActuelle();
            // Un point de moins que le palier : toujours au niveau précédent
            progression.ajouterExperience(manquant - 1);
            assertEquals(niveauVise - 1, progression.getNiveau(), "juste avant le palier du niveau " + niveauVise);
            progression.ajouterExperience(1);
            assertEquals(niveauVise, progression.getNiveau(), "palier du niveau " + niveauVise + " atteint");
        }
        assertEquals(Progression.experienceRequisePourNiveau(80), progression.getExperienceActuelle(), "expérience finale");
    }

    @Test
    @DisplayName("un gros gain fait passer plusieurs niveaux d'un coup")
    void plusieursNiveauxDUnCoup() {
        Progression progression = nouvelleProgression();
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(30) + 5);
        assertEquals(30, progression.getNiveau(), "niveau après un gain unique");
        progression.ajouterExperience(Long.MAX_VALUE);
        assertEquals(80, progression.getNiveau(), "un gain énorme mène au niveau 80");
        assertEquals(Progression.experienceRequisePourNiveau(80), progression.getExperienceActuelle(), "surplus perdu");
    }

    @Test
    @DisplayName("blocage de l'expérience au niveau 80")
    void blocageExperienceAuCap() {
        Progression progression = progressionNiveau80();
        long experienceAuCap = progression.getExperienceActuelle();
        progression.ajouterExperience(1);
        progression.ajouterExperience(1_000_000_000L);
        progression.ajouterExperience(Long.MAX_VALUE);
        assertEquals(80, progression.getNiveau(), "niveau inchangé");
        assertEquals(experienceAuCap, progression.getExperienceActuelle(), "expérience inchangée");
    }

    @Test
    @DisplayName("expérience négative refusée")
    void experienceNegativeRefusee() {
        Progression progression = nouvelleProgression();
        assertThrows(IllegalArgumentException.class, () -> progression.ajouterExperience(-1), "gain négatif");
        assertEquals(0L, progression.getExperienceActuelle(), "expérience inchangée");
    }

    // ---------- Niveaux OP ----------

    @Test
    @DisplayName("OP interdit avant le niveau 80")
    void overpowerInterditAvant80() {
        Progression progression = nouvelleProgression();
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(79));
        assertEquals(79, progression.getNiveau(), "niveau 79");
        assertThrows(IllegalStateException.class, progression::debloquerNiveauOverpowerSuivant, "déblocage au niveau 79");
        assertThrows(IllegalStateException.class, () -> progression.choisirNiveauOverpower(0), "choix au niveau 79");
        assertEquals(0, progression.getNiveauOverpowerDebloque(), "rien de débloqué");
    }

    @Test
    @DisplayName("déblocage des 10 niveaux OP")
    void deblocageNiveauxOverpower() {
        Progression progression = progressionNiveau80();
        for (int op = 1; op <= 10; op++) {
            progression.debloquerNiveauOverpowerSuivant();
            assertEquals(op, progression.getNiveauOverpowerDebloque(), "OP débloqué");
            // Débloquer ne sélectionne pas
            assertEquals(0, progression.getNiveauOverpower(), "OP sélectionné inchangé");
        }
        assertThrows(IllegalStateException.class, progression::debloquerNiveauOverpowerSuivant, "11e déblocage");
        assertEquals(10, progression.getNiveauOverpowerDebloque(), "plafond à OP 10");

        progression.choisirNiveauOverpower(10);
        assertEquals(10, progression.getNiveauOverpower(), "OP 10 sélectionné");
        assertEquals(90, progression.getNiveauEffectif(), "niveau effectif 80 + 10");
        progression.choisirNiveauOverpower(0);
        assertEquals(80, progression.getNiveauEffectif(), "retour sans OP");
    }

    @Test
    @DisplayName("bornes strictes du choix du niveau OP")
    void bornesChoixOverpower() {
        Progression progression = progressionNiveau80();
        assertThrows(IllegalArgumentException.class, () -> progression.choisirNiveauOverpower(1), "OP 1 non débloqué");
        progression.debloquerNiveauOverpowerSuivant();
        progression.debloquerNiveauOverpowerSuivant();
        progression.choisirNiveauOverpower(2);
        assertThrows(IllegalArgumentException.class, () -> progression.choisirNiveauOverpower(3), "au-dessus du débloqué");
        assertThrows(IllegalArgumentException.class, () -> progression.choisirNiveauOverpower(-1), "négatif");
        assertEquals(2, progression.getNiveauOverpower(), "choix valide conservé après les refus");
    }

    // ---------- Statistiques ----------

    @Test
    @DisplayName("croissance exponentielle des statistiques")
    void croissanceExponentielle() {
        Progression progression = nouvelleProgression();
        assertEquals(PV_BASE, progression.getPvMax(), "PV au niveau 1");
        assertEquals(MELEE_BASE, progression.getDegatsMelee(), "corps à corps au niveau 1");

        progression.ajouterExperience(Progression.experienceRequisePourNiveau(80));
        assertEquals((int) Math.round(PV_BASE * Math.pow(1.13, 79)), progression.getPvMax(), "PV au niveau 80");

        for (int i = 0; i < 10; i++) {
            progression.debloquerNiveauOverpowerSuivant();
        }
        progression.choisirNiveauOverpower(10);
        assertEquals((int) Math.round(PV_BASE * Math.pow(1.13, 89)), progression.getPvMax(), "PV en OP 10 (niveau effectif 90)");
        assertEquals((int) Math.round(MELEE_BASE * Math.pow(1.13, 89)), progression.getDegatsMelee(), "corps à corps en OP 10");
    }

    @Test
    @DisplayName("points de compétence plafonnés au niveau 80, OP compris")
    void pointsCompetence() {
        Progression progression = nouvelleProgression();
        assertEquals(0, progression.getPointsCompetence(), "niveau 1");
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(5));
        assertEquals(0, progression.getPointsCompetence(), "niveau 5");
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(6) - progression.getExperienceActuelle());
        assertEquals(1, progression.getPointsCompetence(), "niveau 6");
        progression.ajouterExperience(Long.MAX_VALUE);
        assertEquals(75, progression.getPointsCompetence(), "niveau 80");
        for (int i = 0; i < 10; i++) {
            progression.debloquerNiveauOverpowerSuivant();
        }
        progression.choisirNiveauOverpower(10);
        assertEquals(75, progression.getPointsCompetence(), "OP 10 : toujours 75");
    }

    // ---------- Pénalité d'écart de niveau ----------

    @Test
    @DisplayName("pénalité : OP 10 contre un ennemi niveau 90")
    void penaliteOverpower10ContreNiveau90() {
        Progression progression = progressionNiveau80();
        for (int i = 0; i < 10; i++) {
            progression.debloquerNiveauOverpowerSuivant();
        }
        progression.choisirNiveauOverpower(10);
        assertEquals(90, progression.getNiveauEffectif(), "niveau effectif 90");
        // L'écart se mesure sur le niveau réel (80) : 10 niveaux, 0,88^10 ≈ 0,2785
        assertEquals(Math.pow(0.88, 10), progression.getMultiplicateurDegatsInfliges(90), TOLERANCE, "multiplicateur contre un niveau 90");
        assertEquals(0.2785, Math.round(progression.getMultiplicateurDegatsInfliges(90) * 10000) / 10000.0, TOLERANCE, "valeur arrondie");
    }

    @Test
    @DisplayName("pénalité : ennemi plus faible, égal, et plancher de 5 %")
    void penaliteCasLimites() {
        Progression progression = progressionNiveau80();
        assertEquals(1.0, progression.getMultiplicateurDegatsInfliges(1), TOLERANCE, "ennemi niveau 1");
        assertEquals(1.0, progression.getMultiplicateurDegatsInfliges(80), TOLERANCE, "ennemi de même niveau");
        assertEquals(0.88, progression.getMultiplicateurDegatsInfliges(81), TOLERANCE, "un niveau d'écart");
        // 0,88^24 ≈ 0,0465 < 0,05 : plancher
        assertEquals(0.05, progression.getMultiplicateurDegatsInfliges(104), TOLERANCE, "plancher de 5 %");
        assertEquals(0.05, progression.getMultiplicateurDegatsInfliges(1000), TOLERANCE, "écart énorme");
    }

    // ---------- Ennemis ----------

    @Test
    @DisplayName("ennemis : PV et dégâts × 1,13^(niveau − 1)")
    void statistiquesEnnemi() {
        assertEquals(5, Progression.statistiqueAuNiveau(5, 1), "niveau 1 : valeur de base");
        assertEquals((int) Math.round(5 * Math.pow(1.13, 9)), Progression.statistiqueAuNiveau(5, 10), "niveau 10");
        assertEquals((int) Math.round(60 * Math.pow(1.13, 79)), Progression.statistiqueAuNiveau(60, 80), "niveau 80");
    }

    @Test
    @DisplayName("ennemis : XP = xpBase × archétype × niveau^1,8")
    void experienceEnnemi() {
        assertEquals(60L, Progression.experienceEnnemi(1.0, 1), "archétype 1, niveau 1");
        assertEquals(Math.round(60 * 1.3 * Math.pow(10, 1.8)), Progression.experienceEnnemi(1.3, 10), "archétype 1,3, niveau 10");
    }

    @Test
    @DisplayName("pénalité d'écart de niveau sur l'expérience")
    void penaliteExperience() {
        Progression progression = progressionNiveau80();
        assertEquals(1.0, progression.getPenaliteEcartNiveau(80), TOLERANCE, "ennemi de même niveau");
        assertEquals(1.0, progression.getPenaliteEcartNiveau(85), TOLERANCE, "ennemi plus fort");
        assertEquals(0.88, progression.getPenaliteEcartNiveau(79), TOLERANCE, "un niveau d'écart");
        assertEquals(0.05, progression.getPenaliteEcartNiveau(1), TOLERANCE, "plancher de 5 %");
    }

    // ---------- Barre d'expérience ----------

    @Test
    @DisplayName("avancement dans le niveau (barre d'expérience)")
    void avancementNiveau() {
        Progression progression = nouvelleProgression();
        assertEquals(0.0, progression.getAvancementNiveau(), TOLERANCE, "niveau 1 sans expérience");
        long palier2 = Progression.experienceRequisePourNiveau(2);
        progression.ajouterExperience(palier2 / 2);
        assertEquals((double) (palier2 / 2) / palier2, progression.getAvancementNiveau(), TOLERANCE, "à mi-chemin du niveau 2");
        progression.ajouterExperience(palier2 - palier2 / 2);
        assertEquals(0.0, progression.getAvancementNiveau(), TOLERANCE, "palier du niveau 2 tout juste atteint");
        progression.ajouterExperience(Long.MAX_VALUE);
        assertEquals(1.0, progression.getAvancementNiveau(), TOLERANCE, "niveau 80 : barre pleine");
    }

    // ---------- Intégration au joueur ----------

    @Test
    @DisplayName("joueur : PV max suivent le niveau effectif")
    void joueurPvSuiventNiveau() {
        Player joueur = new Player(new Vector2D(0, 0), new Vector2D(0, 0), 5.0, PV_BASE, new KeyHandler(), null);
        Progression progression = joueur.getProgression();
        assertEquals(PV_BASE, joueur.getPvMax(), "PV max au niveau 1");

        joueur.subirDegats(1000);
        joueur.soigner(3);
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(80));
        assertEquals(progression.getPvMax(), joueur.getPvMax(), "PV max au niveau 80");
        assertEquals(joueur.getPvMax(), joueur.getPv(), "montée de niveau : PV remis au maximum");

        for (int i = 0; i < 10; i++) {
            progression.debloquerNiveauOverpowerSuivant();
        }
        progression.choisirNiveauOverpower(10);
        int pvAvantOp = joueur.getPv();
        assertEquals(progression.getPvMax(), joueur.getPvMax(), "PV max en OP 10");
        assertEquals(pvAvantOp, joueur.getPv(), "choisir un OP plus haut ne soigne pas");

        progression.choisirNiveauOverpower(0);
        assertEquals(progression.getPvMax(), joueur.getPvMax(), "PV max revenus au niveau 80");
        assertEquals(joueur.getPvMax(), joueur.getPv(), "PV plafonnés au nouveau maximum");
    }

    // ---------- Outils ----------

    private Progression nouvelleProgression() {
        Progression progression = new Progression(PV_BASE, MELEE_BASE);
        assertEquals(Progression.ModePartie.NORMAL, progression.getModeActuel(), "mode par défaut");
        assertEquals(1, progression.getNiveau(), "niveau de départ");
        return progression;
    }

    private Progression progressionNiveau80() {
        Progression progression = nouvelleProgression();
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(80));
        assertEquals(80, progression.getNiveau(), "niveau 80 atteint");
        return progression;
    }

}
