package world;

import entity.Player;
import main.GamePanel;
import math.Vector2D;
import tile.Tile;
import tile.TileManager;

import java.awt.Rectangle;

/**
 * Vérifie les collisions entre les entités, les tuiles solides et les obstacles posés sur la carte (coffres)
 */
public class CollisionChecker {
    private final TileManager tileManager;
    // Cases rendues solides par un objet posé dessus (ex. un coffre), indexées par [ligne][colonne]
    private final boolean[][] obstacles;

    public CollisionChecker(TileManager tileManager) {
        this.tileManager = tileManager;
        int[][] map = tileManager.getMapTileNum();
        this.obstacles = new boolean[map.length][];
        for (int ligne = 0; ligne < map.length; ligne++) {
            this.obstacles[ligne] = new boolean[map[ligne].length];
        }
    }

    /**
     * Rend une case solide, quelle que soit sa tuile
     * @param ligne l'indice de la ligne
     * @param colonne l'indice de la colonne
     */
    public void ajouterObstacle(int ligne, int colonne) {
        obstacles[ligne][colonne] = true;
    }

    /**
     * Vérifie si le joueur peut se déplacer vers sa position suivante
     * @param p le joueur
     * @return true si la hitbox à la position suivante ne touche aucune tuile solide
     */
    public boolean CheckCollision(Player p)
    {
        boolean canMove = false;
        Vector2D pNextPos = p.getNextPosition();
        Rectangle hitbox = p.getHitbox();
        double left = pNextPos.getX() + hitbox.x;
        double top = pNextPos.getY() + hitbox.y;
        double right = left + hitbox.width - 1;
        double bottom = top + hitbox.height - 1;
        canMove = isFree(left, top) && isFree(right, top) && isFree(left, bottom) && isFree(right, bottom);
        return canMove;
    }

    /**
     * Indique si un point du monde est sur une tuile traversable (utilisé par les balles)
     * @param x coordonnée x en pixels
     * @param y coordonnée y en pixels
     * @return false si la tuile est solide ou hors de la carte
     */
    public boolean estLibre(double x, double y) {
        return isFree(x, y);
    }

    /**
     * Indique si le point (x, y) est sur une tuile traversable
     * @param x coordonnée x en pixels
     * @param y coordonnée y en pixels
     * @return false si la tuile est solide, bloquée par un obstacle ou hors de la carte
     */
    private boolean isFree(double x, double y) {
        int col = (int) Math.floor(x / GamePanel.TILE_SIZE);
        int row = (int) Math.floor(y / GamePanel.TILE_SIZE);
        int[][] map = tileManager.getMapTileNum();
        if (row < 0 || row >= map.length || col < 0 || col >= map[row].length) {
            return false;
        }
        if (obstacles[row][col]) {
            return false;
        }
        Tile tile = tileManager.getTiles()[map[row][col]];
        return tile == null || !tile.isCollision();
    }
}
