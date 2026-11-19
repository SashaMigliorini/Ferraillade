package world;

import algoparcour.ChampDeDistances;
import algoparcour.ChampDeDistancesBloc;
import entity.BossGeant;
import entity.Player;
import entity.Progression;
import entity.TypeBoss;
import graphe.Graphe;
import graphe.Sommet;
import input.KeyHandler;
import math.Vector2D;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tile.TileManager;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du boss final : caractéristiques, placement au centre de l'arène et poursuite du joueur
 */
class BossFinalTest {
    private static final int TAILLE = 64;

    private Graphe graphe;
    private ChampDeDistances champ;
    private GrilleOccupation occupation;
    private Player joueur;

    @BeforeEach
    void charger() {
        TileManager tileManager = new TileManager("/res/map/arene.txt");
        graphe = new Graphe(tileManager);
        // Joueur posé devant la porte nord de l'arène
        joueur = new Player(new Vector2D(24 * TAILLE, TAILLE), new Vector2D(0, 0), 5.0, 10, new KeyHandler(), null);
        champ = new ChampDeDistances(graphe);
        champ.calculer(graphe.GetSommet(1, 24));
        occupation = new GrilleOccupation(graphe.getNbLignes(), graphe.getNbColonnes());
    }

    private BossGeant placerAuCentre() {
        Sommet centre = graphe.GetSommet(graphe.getNbLignes() / 2, graphe.getNbColonnes() / 2);
        return GenerateurMonstres.placerBoss(TypeBoss.BOSS_FINAL, graphe, champ, occupation, joueur, centre, new Random(1));
    }

    @Test
    void caracteristiquesAuNiveau1() {
        BossGeant boss = placerAuCentre();
        assertNotNull(boss);
        assertEquals(TypeBoss.BOSS_FINAL, boss.getType());
        assertEquals(1, boss.getNiveau());
        assertEquals(TypeBoss.BOSS_FINAL.getPvMax(), boss.getPvMax());
        assertEquals(TypeBoss.BOSS_FINAL.getVitesse(), boss.getSpeed());
        assertEquals(2 * TAILLE, boss.getTailleSprite(), "2 x 2 cases");
    }

    @Test
    void lExperienceSuitLArchetypeDuBoss() {
        BossGeant boss = placerAuCentre();
        assertEquals(Progression.experienceEnnemi(TypeBoss.BOSS_FINAL.getMultiplicateurExperience(), 1),
                boss.getExperienceDonnee());
        assertTrue(TypeBoss.BOSS_FINAL.getMultiplicateurExperience() > TypeBoss.ARAIGNEE.getMultiplicateurExperience());
    }

    @Test
    void ilApparaitAuCentreDeLArene() {
        BossGeant boss = placerAuCentre();
        int ligne = (int) (boss.getPosition().getY() / TAILLE);
        int colonne = (int) (boss.getPosition().getX() / TAILLE);
        assertEquals(25, ligne);
        assertEquals(25, colonne);
        // Son bloc entier est réservé
        for (int dl = 0; dl < BossGeant.TAILLE_CASES; dl++) {
            for (int dc = 0; dc < BossGeant.TAILLE_CASES; dc++) {
                assertTrue(!occupation.estLibre(graphe.GetSommet(ligne + dl, colonne + dc), null));
            }
        }
    }

    @Test
    void ilApparaitLoinDuJoueur() {
        BossGeant boss = placerAuCentre();
        ChampDeDistancesBloc champBloc = new ChampDeDistancesBloc(graphe, BossGeant.TAILLE_CASES);
        champBloc.calculer(champ.getSource());
        int distance = champBloc.distance((int) (boss.getPosition().getY() / TAILLE),
                (int) (boss.getPosition().getX() / TAILLE));
        assertTrue(distance >= 15, "distance " + distance);
    }

    @Test
    void ilSeRapprocheDuJoueur() {
        BossGeant boss = placerAuCentre();
        double avant = boss.getPosition().getY();
        for (int i = 0; i < 120; i++) {
            boss.update();
        }
        assertTrue(boss.getPosition().getY() < avant, "le boss doit remonter vers le joueur au nord");
    }
}
