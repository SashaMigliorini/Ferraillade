package world;

import algoparcour.ChampDeDistances;
import graphe.Graphe;
import graphe.Sommet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tile.TileManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de la carte de la salle du boss final (arene.txt) : taille, accessibilité et portes
 */
class CarteAreneTest {
    private static final String CHEMIN = "/res/map/arene.txt";

    private TileManager tileManager;
    private Graphe graphe;
    private ChampDeDistances depuisApparition;

    @BeforeEach
    void charger() {
        tileManager = new TileManager(CHEMIN);
        graphe = new Graphe(tileManager);
        depuisApparition = new ChampDeDistances(graphe);
        depuisApparition.calculer(graphe.GetSommet(10, 10));
    }

    @Test
    void laCarteFait50Sur50() {
        int[][] map = tileManager.getMapTileNum();
        assertEquals(50, map.length);
        for (int[] ligne : map) {
            assertEquals(50, ligne.length);
        }
    }

    @Test
    void lePointDApparitionEstDuSol() {
        assertTrue(graphe.estTraversable(graphe.GetSommet(10, 10)));
    }

    @Test
    void toutesLesCasesDeSolSontAccessibles() {
        for (Sommet sommet : graphe.getSommetsTraversables()) {
            assertNotEquals(ChampDeDistances.INACCESSIBLE, depuisApparition.distance(sommet),
                    "case isolée : " + sommet.getCoordonnees());
        }
    }

    @Test
    void lesPortesNordEtSudSontTrouveesAuMilieuDuBord() {
        Porte nord = Porte.trouver(tileManager, graphe, depuisApparition, Porte.Cote.HAUT, 3);
        Porte sud = Porte.trouver(tileManager, graphe, depuisApparition, Porte.Cote.BAS, 0);
        assertNotNull(nord);
        assertNotNull(sud);
        // Portes de 2 cases encastrées dans le bord, centrées sur les colonnes 24 et 25
        assertEquals(0, nord.getZone().y);
        assertEquals(24 * 64, nord.getZone().x);
        assertEquals(49 * 64, sud.getZone().y);
        assertEquals(24 * 64, sud.getZone().x);
    }
}
