package entity;

import input.KeyHandler;
import math.Vector2D;

/**
 * Tests de la progression façon Borderlands 2 (sans bibliothèque externe : chaque test est une méthode,
 * lancée par main, qui lève une AssertionError en cas d'échec).
 * <p>
 * Compilation et lancement depuis la racine, après avoir compilé le jeu dans out/ :
 * <pre>
 * javac -d out -cp out $(find test -name "*.java") && java -cp out entity.ProgressionTest
 * </pre>
 */
public class ProgressionTest {
    private static final int PV_BASE = 10;
    private static final int MELEE_BASE = 1;
    private static final double TOLERANCE = 1e-9;

    private static int reussis = 0;
    private static int echoues = 0;

    public static void main(String[] args) {
        lancer("palier d'expérience : formule 60·n^2,8 − 60", ProgressionTest::palierExperience);
        lancer("montée progressive du niveau 1 au niveau 80", ProgressionTest::monteeJusquAuNiveau80);
        lancer("un gros gain fait passer plusieurs niveaux d'un coup", ProgressionTest::plusieursNiveauxDUnCoup);
        lancer("blocage de l'expérience au niveau 80", ProgressionTest::blocageExperienceAuCap);
        lancer("expérience négative refusée", ProgressionTest::experienceNegativeRefusee);
        lancer("OP interdit avant le niveau 80", ProgressionTest::overpowerInterditAvant80);
        lancer("déblocage des 10 niveaux OP", ProgressionTest::deblocageNiveauxOverpower);
        lancer("bornes strictes du choix du niveau OP", ProgressionTest::bornesChoixOverpower);
        lancer("croissance exponentielle des statistiques", ProgressionTest::croissanceExponentielle);
        lancer("points de compétence plafonnés au niveau 80, OP compris", ProgressionTest::pointsCompetence);
        lancer("pénalité : OP 10 contre un ennemi niveau 90", ProgressionTest::penaliteOverpower10ContreNiveau90);
        lancer("pénalité : ennemi plus faible, égal, et plancher de 5 %", ProgressionTest::penaliteCasLimites);
        lancer("ennemis : PV et dégâts × 1,13^(niveau − 1)", ProgressionTest::statistiquesEnnemi);
        lancer("ennemis : XP = xpBase × archétype × niveau^1,8", ProgressionTest::experienceEnnemi);
        lancer("pénalité d'écart de niveau sur l'expérience", ProgressionTest::penaliteExperience);
        lancer("joueur : PV max suivent le niveau effectif", ProgressionTest::joueurPvSuiventNiveau);
        lancer("avancement dans le niveau (barre d'expérience)", ProgressionTest::avancementNiveau);

        System.out.println();
        System.out.println(reussis + " réussi(s), " + echoues + " échoué(s)");
        System.exit(echoues == 0 ? 0 : 1);
    }

    // ---------- Expérience et niveaux ----------

    private static void palierExperience() {
        egal(0L, Progression.experienceRequisePourNiveau(1), "niveau 1");
        egal((long) Math.floor(60 * Math.pow(2, 2.8) - 60), Progression.experienceRequisePourNiveau(2), "niveau 2");
        egal((long) Math.floor(60 * Math.pow(80, 2.8) - 60), Progression.experienceRequisePourNiveau(80), "niveau 80");
    }

    private static void monteeJusquAuNiveau80() {
        Progression progression = nouvelleProgression();
        for (int niveauVise = 2; niveauVise <= 80; niveauVise++) {
            long manquant = Progression.experienceRequisePourNiveau(niveauVise) - progression.getExperienceActuelle();
            // Un point de moins que le palier : toujours au niveau précédent
            progression.ajouterExperience(manquant - 1);
            egal(niveauVise - 1, progression.getNiveau(), "juste avant le palier du niveau " + niveauVise);
            progression.ajouterExperience(1);
            egal(niveauVise, progression.getNiveau(), "palier du niveau " + niveauVise + " atteint");
        }
        egal(Progression.experienceRequisePourNiveau(80), progression.getExperienceActuelle(), "expérience finale");
    }

    private static void plusieursNiveauxDUnCoup() {
        Progression progression = nouvelleProgression();
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(30) + 5);
        egal(30, progression.getNiveau(), "niveau après un gain unique");
        progression.ajouterExperience(Long.MAX_VALUE);
        egal(80, progression.getNiveau(), "un gain énorme mène au niveau 80");
        egal(Progression.experienceRequisePourNiveau(80), progression.getExperienceActuelle(), "surplus perdu");
    }

    private static void blocageExperienceAuCap() {
        Progression progression = progressionNiveau80();
        long experienceAuCap = progression.getExperienceActuelle();
        progression.ajouterExperience(1);
        progression.ajouterExperience(1_000_000_000L);
        progression.ajouterExperience(Long.MAX_VALUE);
        egal(80, progression.getNiveau(), "niveau inchangé");
        egal(experienceAuCap, progression.getExperienceActuelle(), "expérience inchangée");
    }

    private static void experienceNegativeRefusee() {
        Progression progression = nouvelleProgression();
        leve(IllegalArgumentException.class, () -> progression.ajouterExperience(-1), "gain négatif");
        egal(0L, progression.getExperienceActuelle(), "expérience inchangée");
    }

    // ---------- Niveaux OP ----------

    private static void overpowerInterditAvant80() {
        Progression progression = nouvelleProgression();
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(79));
        egal(79, progression.getNiveau(), "niveau 79");
        leve(IllegalStateException.class, progression::debloquerNiveauOverpowerSuivant, "déblocage au niveau 79");
        leve(IllegalStateException.class, () -> progression.choisirNiveauOverpower(0), "choix au niveau 79");
        egal(0, progression.getNiveauOverpowerDebloque(), "rien de débloqué");
    }

    private static void deblocageNiveauxOverpower() {
        Progression progression = progressionNiveau80();
        for (int op = 1; op <= 10; op++) {
            progression.debloquerNiveauOverpowerSuivant();
            egal(op, progression.getNiveauOverpowerDebloque(), "OP débloqué");
            // Débloquer ne sélectionne pas
            egal(0, progression.getNiveauOverpower(), "OP sélectionné inchangé");
        }
        leve(IllegalStateException.class, progression::debloquerNiveauOverpowerSuivant, "11e déblocage");
        egal(10, progression.getNiveauOverpowerDebloque(), "plafond à OP 10");

        progression.choisirNiveauOverpower(10);
        egal(10, progression.getNiveauOverpower(), "OP 10 sélectionné");
        egal(90, progression.getNiveauEffectif(), "niveau effectif 80 + 10");
        progression.choisirNiveauOverpower(0);
        egal(80, progression.getNiveauEffectif(), "retour sans OP");
    }

    private static void bornesChoixOverpower() {
        Progression progression = progressionNiveau80();
        leve(IllegalArgumentException.class, () -> progression.choisirNiveauOverpower(1), "OP 1 non débloqué");
        progression.debloquerNiveauOverpowerSuivant();
        progression.debloquerNiveauOverpowerSuivant();
        progression.choisirNiveauOverpower(2);
        leve(IllegalArgumentException.class, () -> progression.choisirNiveauOverpower(3), "au-dessus du débloqué");
        leve(IllegalArgumentException.class, () -> progression.choisirNiveauOverpower(-1), "négatif");
        egal(2, progression.getNiveauOverpower(), "choix valide conservé après les refus");
    }

    // ---------- Statistiques ----------

    private static void croissanceExponentielle() {
        Progression progression = nouvelleProgression();
        egal(PV_BASE, progression.getPvMax(), "PV au niveau 1");
        egal(MELEE_BASE, progression.getDegatsMelee(), "corps à corps au niveau 1");

        progression.ajouterExperience(Progression.experienceRequisePourNiveau(80));
        egal((int) Math.round(PV_BASE * Math.pow(1.13, 79)), progression.getPvMax(), "PV au niveau 80");

        for (int i = 0; i < 10; i++) {
            progression.debloquerNiveauOverpowerSuivant();
        }
        progression.choisirNiveauOverpower(10);
        egal((int) Math.round(PV_BASE * Math.pow(1.13, 89)), progression.getPvMax(), "PV en OP 10 (niveau effectif 90)");
        egal((int) Math.round(MELEE_BASE * Math.pow(1.13, 89)), progression.getDegatsMelee(), "corps à corps en OP 10");
    }

    private static void pointsCompetence() {
        Progression progression = nouvelleProgression();
        egal(0, progression.getPointsCompetence(), "niveau 1");
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(5));
        egal(0, progression.getPointsCompetence(), "niveau 5");
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(6) - progression.getExperienceActuelle());
        egal(1, progression.getPointsCompetence(), "niveau 6");
        progression.ajouterExperience(Long.MAX_VALUE);
        egal(75, progression.getPointsCompetence(), "niveau 80");
        for (int i = 0; i < 10; i++) {
            progression.debloquerNiveauOverpowerSuivant();
        }
        progression.choisirNiveauOverpower(10);
        egal(75, progression.getPointsCompetence(), "OP 10 : toujours 75");
    }

    // ---------- Pénalité d'écart de niveau ----------

    private static void penaliteOverpower10ContreNiveau90() {
        Progression progression = progressionNiveau80();
        for (int i = 0; i < 10; i++) {
            progression.debloquerNiveauOverpowerSuivant();
        }
        progression.choisirNiveauOverpower(10);
        egal(90, progression.getNiveauEffectif(), "niveau effectif 90");
        // L'écart se mesure sur le niveau réel (80) : 10 niveaux, 0,88^10 ≈ 0,2785
        proche(Math.pow(0.88, 10), progression.getMultiplicateurDegatsInfliges(90), "multiplicateur contre un niveau 90");
        proche(0.2785, Math.round(progression.getMultiplicateurDegatsInfliges(90) * 10000) / 10000.0, "valeur arrondie");
    }

    private static void penaliteCasLimites() {
        Progression progression = progressionNiveau80();
        proche(1.0, progression.getMultiplicateurDegatsInfliges(1), "ennemi niveau 1");
        proche(1.0, progression.getMultiplicateurDegatsInfliges(80), "ennemi de même niveau");
        proche(0.88, progression.getMultiplicateurDegatsInfliges(81), "un niveau d'écart");
        // 0,88^24 ≈ 0,0465 < 0,05 : plancher
        proche(0.05, progression.getMultiplicateurDegatsInfliges(104), "plancher de 5 %");
        proche(0.05, progression.getMultiplicateurDegatsInfliges(1000), "écart énorme");
    }

    // ---------- Ennemis ----------

    private static void statistiquesEnnemi() {
        egal(5, Progression.statistiqueAuNiveau(5, 1), "niveau 1 : valeur de base");
        egal((int) Math.round(5 * Math.pow(1.13, 9)), Progression.statistiqueAuNiveau(5, 10), "niveau 10");
        egal((int) Math.round(60 * Math.pow(1.13, 79)), Progression.statistiqueAuNiveau(60, 80), "niveau 80");
    }

    private static void experienceEnnemi() {
        egal(60L, Progression.experienceEnnemi(1.0, 1), "archétype 1, niveau 1");
        egal(Math.round(60 * 1.3 * Math.pow(10, 1.8)), Progression.experienceEnnemi(1.3, 10), "archétype 1,3, niveau 10");
    }

    private static void penaliteExperience() {
        Progression progression = progressionNiveau80();
        proche(1.0, progression.getPenaliteEcartNiveau(80), "ennemi de même niveau");
        proche(1.0, progression.getPenaliteEcartNiveau(85), "ennemi plus fort");
        proche(0.88, progression.getPenaliteEcartNiveau(79), "un niveau d'écart");
        proche(0.05, progression.getPenaliteEcartNiveau(1), "plancher de 5 %");
    }

    // ---------- Barre d'expérience ----------

    private static void avancementNiveau() {
        Progression progression = nouvelleProgression();
        proche(0.0, progression.getAvancementNiveau(), "niveau 1 sans expérience");
        long palier2 = Progression.experienceRequisePourNiveau(2);
        progression.ajouterExperience(palier2 / 2);
        proche((double) (palier2 / 2) / palier2, progression.getAvancementNiveau(), "à mi-chemin du niveau 2");
        progression.ajouterExperience(palier2 - palier2 / 2);
        proche(0.0, progression.getAvancementNiveau(), "palier du niveau 2 tout juste atteint");
        progression.ajouterExperience(Long.MAX_VALUE);
        proche(1.0, progression.getAvancementNiveau(), "niveau 80 : barre pleine");
    }

    // ---------- Intégration au joueur ----------

    private static void joueurPvSuiventNiveau() {
        Player joueur = new Player(new Vector2D(0, 0), new Vector2D(0, 0), 5.0, PV_BASE, new KeyHandler(), null);
        Progression progression = joueur.getProgression();
        egal(PV_BASE, joueur.getPvMax(), "PV max au niveau 1");

        joueur.subirDegats(1000);
        joueur.soigner(3);
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(80));
        egal(progression.getPvMax(), joueur.getPvMax(), "PV max au niveau 80");
        egal(joueur.getPvMax(), joueur.getPv(), "montée de niveau : PV remis au maximum");

        for (int i = 0; i < 10; i++) {
            progression.debloquerNiveauOverpowerSuivant();
        }
        progression.choisirNiveauOverpower(10);
        int pvAvantOp = joueur.getPv();
        egal(progression.getPvMax(), joueur.getPvMax(), "PV max en OP 10");
        egal(pvAvantOp, joueur.getPv(), "choisir un OP plus haut ne soigne pas");

        progression.choisirNiveauOverpower(0);
        egal(progression.getPvMax(), joueur.getPvMax(), "PV max revenus au niveau 80");
        egal(joueur.getPvMax(), joueur.getPv(), "PV plafonnés au nouveau maximum");
    }

    // ---------- Outils ----------

    private static Progression nouvelleProgression() {
        Progression progression = new Progression(PV_BASE, MELEE_BASE);
        egal(Progression.ModePartie.NORMAL, progression.getModeActuel(), "mode par défaut");
        egal(1, progression.getNiveau(), "niveau de départ");
        return progression;
    }

    private static Progression progressionNiveau80() {
        Progression progression = nouvelleProgression();
        progression.ajouterExperience(Progression.experienceRequisePourNiveau(80));
        egal(80, progression.getNiveau(), "niveau 80 atteint");
        return progression;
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
            throw new AssertionError(message + " — attendu " + attendu + ", obtenu " + obtenu);
        }
    }

    private static void proche(double attendu, double obtenu, String message) {
        if (Math.abs(attendu - obtenu) > TOLERANCE) {
            throw new AssertionError(message + " — attendu " + attendu + ", obtenu " + obtenu);
        }
    }

    private static void leve(Class<? extends RuntimeException> attendue, Runnable action, String message) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (attendue.isInstance(e)) {
                return;
            }
            throw new AssertionError(message + " — exception " + attendue.getSimpleName() + " attendue, obtenu " + e);
        }
        throw new AssertionError(message + " — exception " + attendue.getSimpleName() + " attendue, rien n'a été levé");
    }
}
