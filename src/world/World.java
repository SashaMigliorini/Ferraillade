package world;

import entity.Entity;
import entity.Player;
import input.KeyHandler;
import math.Vector2D;
import tile.TileManager;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class World {
    private final Player player;
    private final List<Entity> entities;
    private final TileManager tileManager;
    private int worldWidth;
    private int worldHeight;
    private int screenWidth;
    private int screenHeight;
    private final CollisionChecker collisionChecker;

    public World(KeyHandler keyHandler) {
        this.entities = new ArrayList<>();
        this.tileManager = new TileManager(this);
        this.collisionChecker = new CollisionChecker(this.tileManager);
        this.player = new Player(
                new Vector2D(100, 100),
                new Vector2D(0, 0),
                5.0,
                keyHandler,
                this.collisionChecker
        );
        this.entities.add(this.player);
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
     * Dessine le contenu du monde
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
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

    public TileManager getTileManager() {
        return tileManager;
    }
}