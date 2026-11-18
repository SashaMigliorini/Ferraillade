package main;

import input.KeyHandler;
import ui.EcranGameOver;
import ui.Hud;
import world.World;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Toolkit;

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
    // Durée d'affichage de l'écran Game Over avant la fermeture du jeu (3 secondes)
    private static final int DUREE_GAME_OVER = 180;
    private Thread gameThread;
    private final KeyHandler keyHandler;
    private final World world;
    private final Hud hud;
    // Images restantes avant la fermeture, -1 tant que le joueur est en vie
    private int framesGameOver = -1;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.keyHandler = new KeyHandler();
        this.addKeyListener(this.keyHandler);
        this.setFocusable(true);
        this.world = new World(this.keyHandler);
        this.hud = new Hud(this.world.getPlayer());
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
                // Sous Linux (X11), sans sync() l'affichage est mis en tampon et saccade
                Toolkit.getDefaultToolkit().sync();
                delta--;
            } else {
                // Rend la main au processeur au lieu de boucler à vide (100 % CPU sinon)
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
    /**
     * Méthode qui met à jour les données du jeu
     */
    public void update() {
        if (this.framesGameOver < 0) {
            this.world.update();
            if (this.world.getPlayer().estMort()) {
                this.framesGameOver = DUREE_GAME_OVER;
            }
            return;
        }
        // Monde figé : on laisse l'écran Game Over affiché puis on ferme le jeu
        this.framesGameOver--;
        if (this.framesGameOver <= 0) {
            System.exit(0);
        }
    }
    /**
     * Méthode qui dessine le contenu du jeu
     * @param g contexte graphique
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        this.world.render(g2);
        g2.dispose();
        // Contexte séparé : l'interface est dessinée en coordonnées écran, sans la caméra du monde
        Graphics2D g2Hud = (Graphics2D) g.create();
        this.hud.render(g2Hud);
        if (this.framesGameOver >= 0) {
            int secondesRestantes = (int) Math.ceil(this.framesGameOver / FPS);
            EcranGameOver.render(g2Hud, secondesRestantes);
        }
        g2Hud.dispose();
    }
}