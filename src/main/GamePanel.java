package main;

import javax.swing.JPanel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import entity.Entity;
import entity.Player;
import entity.Vector2D;

/**
 * Moteur du jeu
 */
public class GamePanel extends JPanel implements Runnable {
    public static final int ORIGINAL_TILE_SIZE = 32;
    public static final int SCALE = 2;
    public static final int TILE_SIZE = ORIGINAL_TILE_SIZE * SCALE;
    public static final int MAX_SCREEN_COLUMN = 16;
    public static final int MAX_SCREEN_ROW = 12;
    public static final int SCREEN_WIDTH = TILE_SIZE * MAX_SCREEN_COLUMN;
    public static final int SCREEN_HEIGHT = TILE_SIZE * MAX_SCREEN_ROW;
    private final double FPS = 60;
    private Thread gameThread;
    private KeyHandler keyHandler;
    private List<Entity> entities;
    private Player player;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.keyHandler = new KeyHandler();
        this.addKeyListener(this.keyHandler);
        this.setFocusable(true);
        this.entities = new ArrayList<>();
        this.player = new Player(
                new Vector2D(50, 50),
                new Vector2D(0, 0),
                5.0,
                this,
                this.keyHandler
        );
        this.entities.add(this.player);
    }

    /**
     * Instancie le Thread du jeu
     */
    public void startGameThread() {
        this.gameThread = new Thread(this);
        this.gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1_000_000_000.0 / FPS; // 16.66 ms en nanosecondes
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (this.gameThread != null && this.gameThread.isAlive()) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                this.update();
                this.repaint();
                delta--;
            }
        }
    }

    /**
     * Méthode qui met à jour les données du jeu
     */
    public void update(){
        for(Entity entity : this.entities){
            entity.update();
        }
    }

    /**
     * Méthode qui dessine le contenu du jeu
     * @param g contexte graphique
     */
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        for(Entity entity : this.entities){
            entity.render(g);
        }
    }
}