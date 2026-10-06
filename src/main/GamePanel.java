package main;

import javax.swing.JPanel;
import java.awt.*;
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
    private Vector2D position;
    private Vector2D velocity;
    private double speed;
    private KeyHandler keyHandler;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.keyHandler = new KeyHandler();
        this.addKeyListener(this.keyHandler);
        this.setFocusable(true);
        this.position = new Vector2D(50, 50);
        this.velocity = new Vector2D(0, 0);
        this.speed = 5;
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
        double dx = this.keyHandler.getRight() - this.keyHandler.getLeft();
        double dy = this.keyHandler.getDown() - this.keyHandler.getUp();
        this.velocity.setVector2D(dx, dy);
        if (this.velocity.length() > 0) {
            this.velocity.normalize();
            this.velocity.multiply(this.speed);
            this.position.add(this.velocity);
        }
    }

    /**
     * Méthode qui dessine le contenu du jeu
     * @param g contexte graphique
     */
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        int screenX = (int) Math.round(this.position.getX());
        int screenY = (int) Math.round(this.position.getY());
        g2d.setColor(Color.PINK);
        g2d.fillRect(screenX, screenY, TILE_SIZE, TILE_SIZE);
        g2d.dispose();
    }
}