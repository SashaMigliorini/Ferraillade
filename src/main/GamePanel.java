package main;

import input.KeyHandler;
import inventaire.Inventaire;
import input.MouseHandler;
import ui.CompteurFps;
import ui.EcranGameOver;
import ui.FenetreInventaire;
import ui.Hud;
import world.World;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.image.BufferStrategy;
import java.util.Random;

/**
 * Moteur du jeu : boucle à pas fixe et rendu actif.
 * Mise à jour et dessin se font tous deux sur le thread du jeu, dans un double tampon (BufferStrategy) :
 * Swing ne redessine jamais l'écran de lui-même, donc il ne lit jamais le monde pendant sa mise à jour.
 */
public class GamePanel extends Canvas implements Runnable {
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
    // Mises à jour rattrapées au plus d'affilée après un ralentissement, pour ne pas geler l'affichage
    private static final int RATTRAPAGE_MAX = 5;
    private volatile Thread gameThread;
    private final KeyHandler keyHandler;
    private final MouseHandler mouseHandler;
    private final World world;
    private final Hud hud;
    // Fenêtre de gestion du butin, remplie au hasard pour l'instant (pas encore reliée au joueur)
    private final FenetreInventaire fenetreInventaire;
    // Curseur actuellement affiché : flèche dans l'inventaire, viseur en jeu
    private boolean curseurInventaire;
    private final CompteurFps compteurFps = new CompteurFps();
    // Images restantes avant la fermeture, -1 tant que le joueur est en vie
    private int framesGameOver = -1;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        // Le dessin est piloté par la boucle de jeu, pas par Swing
        this.setIgnoreRepaint(true);
        this.keyHandler = new KeyHandler();
        this.addKeyListener(this.keyHandler);
        this.mouseHandler = new MouseHandler();
        this.addMouseListener(this.mouseHandler);
        this.addMouseMotionListener(this.mouseHandler);
        this.addMouseWheelListener(this.mouseHandler);
        // Viseur en croix pour indiquer où part le tir
        this.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        this.setFocusable(true);
        this.world = new World(this.keyHandler, this.mouseHandler);
        // La fenêtre affiche l'inventaire du joueur : l'arme choisie dedans est celle qu'il tient en jeu
        Inventaire inventaire = this.world.getPlayer().getInventaire();
        inventaire.remplirAleatoirement(new Random());
        this.fenetreInventaire = new FenetreInventaire(inventaire);
        this.hud = new Hud(this.world.getPlayer());
    }

    /**
     * Crée le double tampon puis lance le Thread du jeu.
     * À appeler une fois la fenêtre affichée (le tampon a besoin d'un composant visible).
     */
    public void startGameThread() {
        this.createBufferStrategy(2);
        this.requestFocus();
        this.gameThread = new Thread(this, "boucle-de-jeu");
        this.gameThread.start();
    }

    /**
     * Boucle à pas fixe : la logique avance toujours de 1/60 s par mise à jour.
     * Après un ralentissement, les mises à jour manquées sont rattrapées (au plus RATTRAPAGE_MAX)
     * avant un seul rendu, pour que la vitesse du jeu ne dépende pas de celle de l'affichage.
     */
    @Override
    public void run() {
        double drawInterval = 1_000_000_000.0 / FPS; // 16.66 ms en nanosecondes
        double delta = 0;
        long lastTime = System.nanoTime();
        while (this.gameThread == Thread.currentThread()) {
            long currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;
            if (delta < 1) {
                // Rend la main au processeur au lieu de boucler à vide (100 % CPU sinon)
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                continue;
            }
            int misesAJour = 0;
            while (delta >= 1 && misesAJour < RATTRAPAGE_MAX) {
                this.update();
                delta--;
                misesAJour++;
            }
            // Trop de retard : on abandonne le reste plutôt que d'accélérer le jeu
            if (delta >= 1) {
                delta = 0;
            }
            this.render();
            this.compteurFps.compterImage();
        }
    }

    /**
     * Méthode qui met à jour les données du jeu
     */
    public void update() {
        if (this.framesGameOver < 0) {
            // Inventaire ouvert : le monde est en pause et la souris sert à déplacer les objets
            boolean inventaireOuvert = this.keyHandler.isInventaireOuvert();
            this.fenetreInventaire.update(inventaireOuvert, this.mouseHandler);
            if (inventaireOuvert != this.curseurInventaire) {
                this.curseurInventaire = inventaireOuvert;
                this.setCursor(Cursor.getPredefinedCursor(inventaireOuvert ? Cursor.DEFAULT_CURSOR : Cursor.CROSSHAIR_CURSOR));
            }
            if (inventaireOuvert) {
                return;
            }
            this.world.update();
            this.hud.update();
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
     * Dessine une image dans le tampon arrière puis l'affiche.
     * Les boucles gèrent la perte du tampon (ex. changement de mode d'affichage) en redessinant.
     */
    private void render() {
        BufferStrategy tampon = this.getBufferStrategy();
        do {
            do {
                Graphics2D g2 = (Graphics2D) tampon.getDrawGraphics();
                try {
                    dessiner(g2);
                } finally {
                    g2.dispose();
                }
            } while (tampon.contentsRestored());
            tampon.show();
        } while (tampon.contentsLost());
        // Sous Linux (X11), sans sync() l'affichage est mis en tampon et saccade
        Toolkit.getDefaultToolkit().sync();
    }

    /**
     * Dessine le contenu du jeu : le monde vu par la caméra, puis l'interface par-dessus
     * @param g2 le contexte graphique du tampon arrière
     */
    private void dessiner(Graphics2D g2) {
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        Graphics2D g2Monde = (Graphics2D) g2.create();
        this.world.render(g2Monde);
        g2Monde.dispose();
        // L'interface est dessinée en coordonnées écran, sans la caméra du monde
        this.hud.render(g2);
        if (this.keyHandler.isInventaireOuvert() && this.framesGameOver < 0) {
            this.fenetreInventaire.render(g2);
        }
        if (this.framesGameOver >= 0) {
            int secondesRestantes = (int) Math.ceil(this.framesGameOver / FPS);
            EcranGameOver.render(g2, secondesRestantes);
        }
        if (this.keyHandler.isAfficherFps()) {
            this.compteurFps.render(g2);
        }
    }
}
