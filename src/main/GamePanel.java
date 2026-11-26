package main;

import input.KeyHandler;
import inventaire.Inventaire;
import input.MouseHandler;
import ui.CompteurFps;
import ui.EcranGameOver;
import ui.FenetreCarte;
import ui.FenetreInventaire;
import ui.Hud;
import ui.MenuPause;
import ui.MenuPrincipal;
import world.World;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.image.BufferStrategy;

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
    // Mises à jour rattrapées au plus d'affilée après un ralentissement, pour ne pas geler l'affichage
    private static final int RATTRAPAGE_MAX = 5;
    private volatile Thread gameThread;
    private final KeyHandler keyHandler;
    private final MouseHandler mouseHandler;
    // Monde, HUD et inventaire sont recréés quand le joueur recommence une partie après sa mort
    private World world;
    private Hud hud;
    // Fenêtre de gestion du butin : elle affiche l'inventaire du joueur
    private FenetreInventaire fenetreInventaire;
    // Menu d'options ouvert avec M, qui met le jeu en pause
    private final MenuPause menuPause = new MenuPause();
    // Carte de la zone courante ouverte avec C, qui met aussi le jeu en pause
    private final FenetreCarte fenetreCarte = new FenetreCarte();
    // Menu affiché au lancement : le monde reste figé derrière tant que le joueur n'a pas choisi « Jouer »
    private final MenuPrincipal menuPrincipal = new MenuPrincipal();
    private boolean enMenuPrincipal = true;
    // Curseur actuellement affiché : flèche dans l'inventaire ou le menu, viseur en jeu
    private boolean curseurInventaire;
    private final CompteurFps compteurFps = new CompteurFps();
    // Fenêtre proposant de recommencer ou de quitter, affichée à la mort du joueur
    private final EcranGameOver ecranGameOver = new EcranGameOver();
    private boolean gameOver;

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
        // Flèche dans le menu principal ; le viseur en croix n'apparaît qu'une fois la partie lancée
        this.curseurInventaire = true;
        this.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        this.setFocusable(true);
        nouvellePartie();
    }

    /**
     * Crée un nouveau monde (première carte, joueur neuf) ainsi que le HUD et l'inventaire qui lui sont liés
     */
    private void nouvellePartie() {
        this.world = new World(this.keyHandler, this.mouseHandler);
        // La fenêtre affiche l'inventaire du joueur : l'arme choisie dedans est celle qu'il tient en jeu
        Inventaire inventaire = this.world.getPlayer().getInventaire();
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
        if (this.enMenuPrincipal) {
            // M, I et C ne doivent rien ouvrir tant que la partie n'a pas commencé
            this.keyHandler.fermerFenetres();
            if (this.menuPrincipal.update(this.keyHandler, this.mouseHandler)) {
                this.enMenuPrincipal = false;
            }
            return;
        }
        if (!this.gameOver) {
            // Menu de pause, inventaire ou carte ouvert : le monde est en pause et la souris sert à l'interface
            this.menuPause.update(this.keyHandler, this.mouseHandler);
            boolean menuOuvert = this.keyHandler.isMenuOuvert();
            boolean inventaireOuvert = this.keyHandler.isInventaireOuvert();
            this.fenetreInventaire.update(inventaireOuvert, this.mouseHandler);
            boolean enPause = menuOuvert || inventaireOuvert || this.keyHandler.isCarteOuverte();
            if (enPause != this.curseurInventaire) {
                this.curseurInventaire = enPause;
                this.setCursor(Cursor.getPredefinedCursor(enPause ? Cursor.DEFAULT_CURSOR : Cursor.CROSSHAIR_CURSOR));
            }
            if (enPause) {
                return;
            }
            this.world.update();
            this.hud.update();
            if (this.world.getPlayer().estMort()) {
                this.gameOver = true;
                this.ecranGameOver.ouvrir();
                // Flèche pour choisir dans la fenêtre de Game Over
                this.curseurInventaire = true;
                this.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
            }
            return;
        }
        // Monde figé : on attend que le joueur choisisse de recommencer ou de quitter
        this.keyHandler.fermerFenetres();
        if (this.ecranGameOver.update(this.keyHandler, this.mouseHandler)) {
            nouvellePartie();
            this.gameOver = false;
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
        if (this.enMenuPrincipal) {
            this.menuPrincipal.render(g2);
            if (this.keyHandler.isAfficherFps()) {
                this.compteurFps.render(g2);
            }
            return;
        }
        // L'interface est dessinée en coordonnées écran, sans la caméra du monde
        this.hud.render(g2);
        if (this.keyHandler.isInventaireOuvert() && !this.gameOver) {
            this.fenetreInventaire.render(g2);
        }
        if (this.keyHandler.isCarteOuverte() && !this.gameOver) {
            this.fenetreCarte.render(g2, this.world);
        }
        if (this.keyHandler.isMenuOuvert() && !this.gameOver) {
            this.menuPause.render(g2, this.keyHandler);
        }
        if (this.gameOver) {
            this.ecranGameOver.render(g2);
        }
        if (this.keyHandler.isAfficherFps()) {
            this.compteurFps.render(g2);
        }
    }
}
