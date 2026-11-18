package world;

import entity.Entity;
import entity.Monstre;
import entity.Player;
import graphe.Graphe;
import input.KeyHandler;
import main.GamePanel;
import math.Vector2D;
import tile.TileManager;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Monde du jeu : la carte, le joueur et les autres entités
 */
public class World {
    private final Player player;
    private final List<Entity> entities;
    private final TileManager tileManager;
    private int worldWidth;
    private int worldHeight;
    private int screenWidth;
    private int screenHeight;
    private final CollisionChecker collisionChecker;
    private final Graphe graphe;

    public World(KeyHandler keyHandler) {
        this.entities = new ArrayList<>();
        this.tileManager = new TileManager(this);
        this.collisionChecker = new CollisionChecker(this.tileManager);
        this.graphe = new Graphe(this.tileManager);
        this.player = new Player(
                new Vector2D(GamePanel.TILE_SIZE * 10, GamePanel.TILE_SIZE * 10),
                new Vector2D(0, 0),
                5.0,
                10,
                keyHandler,
                this.collisionChecker
        );
        this.entities.add(this.player);
        // Démarre à l'opposé du joueur (10,10) sur la carte
        this.entities.add(new Monstre(
                new Vector2D(GamePanel.TILE_SIZE * 40, GamePanel.TILE_SIZE * 40),
                new Vector2D(0, 0),
                3.0,
                5,
                this.graphe,
                this.player
        ));
    }

    /**
     * Met à jour les entités du monde
     */
    public void update() {
        for (Entity entity : this.entities) {
            entity.update();
        }
    }

    /**
     * Dessine le contenu du monde, avec une caméra centrée sur le joueur
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        int cameraX = (int) Math.round(player.getPosition().getX()) - (GamePanel.SCREEN_WIDTH - GamePanel.TILE_SIZE) / 2;
        int cameraY = (int) Math.round(player.getPosition().getY()) - (GamePanel.SCREEN_HEIGHT - GamePanel.TILE_SIZE) / 2;
        g2.translate(-cameraX, -cameraY);
        this.tileManager.render(g2);
        for (Entity entity : this.entities) {
            entity.render(g2);
        }
    }

    /**
     * getter de l'attribut player
     * @return un Player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * getter de l'attribut tileManager
     * @return un TileManager
     */
    public TileManager getTileManager() {
        return tileManager;
    }

    /**
     * getter de l'attribut graphe
     * @return un Graphe
     */
    public Graphe getGraphe() {
        return graphe;
    }
}