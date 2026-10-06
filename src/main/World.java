package main;

import entity.Entity;
import entity.Player;
import entity.Vector2D;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class World {
    private final KeyHandler keyHandler;
    private final Player player;
    private final List<Entity> entities;
    private final TileManager tileManager;

    public World(KeyHandler keyHandler) {
        this.keyHandler = keyHandler;
        this.entities = new ArrayList<>();
        this.player = new Player(
                new Vector2D(100, 100),
                new Vector2D(0, 0),
                5.0
        );
        this.entities.add(this.player);
        this.tileManager = new TileManager(this);
    }

    /**
     * Met à jour les entités du monde
     */
    public void update() {
        Vector2D inputDir = this.keyHandler.getDirection();
        this.player.update(inputDir);

        for (Entity entity : this.entities) {
            if (entity != this.player) {
                entity.update();
            }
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