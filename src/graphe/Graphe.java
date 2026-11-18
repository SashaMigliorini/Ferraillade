package graphe;

import tile.Tile;
import tile.TileManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Graphe de la carte : chaque case est un sommet, indexé par ses coordonnées
 */
public class Graphe {
    // Indexé par [ligne][colonne] : accès direct, sans créer de clé ni calculer de hash
    private final Sommet[][] sommets;
    private final List<Sommet> sommetsTraversables = new ArrayList<>();
    // Cases bloquées par un objet posé sur la carte (ex. un coffre), indexées par [ligne][colonne]
    private final boolean[][] bloques;

    /**
     * Construit le graphe à partir de la carte : un sommet par case,
     * relié à ses voisins haut, bas, gauche et droite quand les deux cases sont traversables
     * @param tileManager le gestionnaire contenant la carte et les types de tuiles
     */
    public Graphe(TileManager tileManager) {
        int[][] map = tileManager.getMapTileNum();
        Tile[] tiles = tileManager.getTiles();

        sommets = new Sommet[map.length][];
        bloques = new boolean[map.length][];
        for (int ligne = 0; ligne < map.length; ligne++) {
            sommets[ligne] = new Sommet[map[ligne].length];
            bloques[ligne] = new boolean[map[ligne].length];
            for (int colonne = 0; colonne < map[ligne].length; colonne++) {
                sommets[ligne][colonne] = new Sommet(tiles[map[ligne][colonne]], new Coordonnees(ligne, colonne));
            }
        }

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int ligne = 0; ligne < map.length; ligne++) {
            for (int colonne = 0; colonne < map[ligne].length; colonne++) {
                Sommet sommet = GetSommet(ligne, colonne);
                if (!estTraversable(sommet)) {
                    continue;
                }
                sommetsTraversables.add(sommet);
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
     *         et qu'aucun objet ne bloque la case
     */
    public boolean estTraversable(Sommet sommet) {
        Coordonnees c = sommet.getCoordonnees();
        if (bloques[c.ligne()][c.colonne()]) {
            return false;
        }
        return sommet.getTypeTile() == null || !sommet.getTypeTile().isCollision();
    }

    /**
     * Bloque une case (un objet y est posé) : elle quitte les sommets traversables
     * et n'est plus voisine d'aucun sommet
     * @param sommet la case à bloquer
     */
    public void bloquer(Sommet sommet) {
        Coordonnees c = sommet.getCoordonnees();
        if (bloques[c.ligne()][c.colonne()]) {
            return;
        }
        bloques[c.ligne()][c.colonne()] = true;
        sommetsTraversables.remove(sommet);
        for (Sommet voisin : sommet.getVoisins()) {
            voisin.getVoisins().remove(sommet);
        }
        sommet.getVoisins().clear();
    }

    /**
     * Getter des sommets dont la case peut être traversée
     * @return une liste non modifiable, dans l'ordre de lecture de la carte
     */
    public List<Sommet> getSommetsTraversables() {
        return Collections.unmodifiableList(sommetsTraversables);
    }

    /**
     * Récupère le sommet d'une case de la carte
     * @param ligne l'indice de la ligne
     * @param colonne l'indice de la colonne
     * @return le Sommet correspondant, ou null s'il n'existe pas
     */
    public Sommet GetSommet(int ligne, int colonne) {
        if (ligne < 0 || ligne >= sommets.length || colonne < 0 || colonne >= sommets[ligne].length) {
            return null;
        }
        return sommets[ligne][colonne];
    }

    /**
     * Getter du nombre de lignes de la carte
     * @return le nombre de lignes
     */
    public int getNbLignes() {
        return sommets.length;
    }

    /**
     * Getter du nombre de colonnes de la carte (celui de la première ligne)
     * @return le nombre de colonnes, 0 si la carte est vide
     */
    public int getNbColonnes() {
        return sommets.length == 0 ? 0 : sommets[0].length;
    }
}
