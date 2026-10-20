package graphe;

import tile.Tile;
import tile.TileManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Graphe de la carte : chaque case est un sommet, indexé par ses coordonnées
 */
public class Graphe {
    private final Map<Coordonnees, Sommet> sommets = new HashMap<>();

    /**
     * Construit le graphe à partir de la carte : un sommet par case,
     * relié à ses voisins haut, bas, gauche et droite quand les deux cases sont traversables
     * @param tileManager le gestionnaire contenant la carte et les types de tuiles
     */
    public Graphe(TileManager tileManager) {
        int[][] map = tileManager.getMapTileNum();
        Tile[] tiles = tileManager.getTiles();

        for (int ligne = 0; ligne < map.length; ligne++) {
            for (int colonne = 0; colonne < map[ligne].length; colonne++) {
                Coordonnees coordonnees = new Coordonnees(ligne, colonne);
                sommets.put(coordonnees, new Sommet(tiles[map[ligne][colonne]], coordonnees));
            }
        }

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int ligne = 0; ligne < map.length; ligne++) {
            for (int colonne = 0; colonne < map[ligne].length; colonne++) {
                Sommet sommet = GetSommet(ligne, colonne);
                if (!estTraversable(sommet)) {
                    continue;
                }
                for (int[] d : directions) {
                    Sommet voisin = GetSommet(ligne + d[0], colonne + d[1]);
                    // voisin null : hors de la carte
                    if (voisin != null && estTraversable(voisin)) {
                        sommet.AjouterVoisins(voisin);
                    }
                }
            }
        }
    }

    /**
     * Indique si la case d'un sommet peut être traversée
     * @param sommet le sommet à tester
     * @return true si la tuile n'est pas solide (une tuile inconnue est traversable, comme dans CollisionChecker)
     */
    private boolean estTraversable(Sommet sommet) {
        return sommet.getTypeTile() == null || !sommet.getTypeTile().isCollision();
    }

    /**
     * Récupère le sommet d'une case de la carte
     * @param ligne l'indice de la ligne
     * @param colonne l'indice de la colonne
     * @return le Sommet correspondant, ou null s'il n'existe pas
     */
    public Sommet GetSommet(int ligne, int colonne) {
        return sommets.get(new Coordonnees(ligne, colonne));
    }
}
