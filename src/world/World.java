package world;

import algoparcour.ChampDeDistances;
import entity.Entity;
import entity.Player;
import entity.TypeMonstre;
import graphe.Graphe;
import graphe.Sommet;
import input.KeyHandler;
import input.MouseHandler;
import main.GamePanel;
import math.Vector2D;
import tile.TileManager;
import weapon.Balle;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Monde du jeu : la carte, le joueur et les autres entités
 */
public class World {
    // Nombre de monstres présents au lancement, d'espèces tirées au hasard
    private static final int NB_MONSTRES = 20;
    // Marge au-dessus du sprite pour la barre de vie des monstres
    private static final int MARGE_BARRE = GamePanel.TILE_SIZE / 4;

    private final Player player;
    private final List<Entity> entities;
    private final List<Balle> balles;
    private final MouseHandler mouseHandler;
    private final TileManager tileManager;
    private final Camera camera = new Camera();
    private final CollisionChecker collisionChecker;
    private final Graphe graphe;
    // Distances de chaque case jusqu'au joueur, partagées par tous les monstres
    private final ChampDeDistances champ;
    private final GrilleOccupation occupation;

    public World(KeyHandler keyHandler, MouseHandler mouseHandler) {
        this.entities = new ArrayList<>();
        this.balles = new ArrayList<>();
        this.mouseHandler = mouseHandler;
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
        this.champ = new ChampDeDistances(this.graphe);
        this.champ.calculer(caseDuJoueur());
        this.occupation = new GrilleOccupation(this.graphe.getNbLignes(), this.graphe.getNbColonnes());
        Random random = new Random();
        this.entities.addAll(GenerateurMonstres.generer(GenerateurMonstres.typesAleatoires(NB_MONSTRES, random),
                this.graphe, this.champ, this.occupation, this.player, random));
        this.camera.centrerSur(this.player);
    }

    /**
     * Met à jour les entités du monde, les tirs du joueur et les balles en vol
     */
    public void update() {
        // Le joueur bouge d'abord : les monstres suivent ensuite le champ calculé depuis sa nouvelle case
        this.player.update();
        this.champ.calculer(caseDuJoueur());
        for (Entity entity : this.entities) {
            if (entity != this.player) {
                entity.update();
            }
        }
        this.camera.centrerSur(this.player);

        // La souris est en coordonnées écran : on lui ajoute la caméra pour viser dans le monde
        this.player.viser(this.mouseHandler.getX() + this.camera.getX(), this.mouseHandler.getY() + this.camera.getY());
        // Chaque cran de molette passe à l'arme suivante (ou précédente)
        int crans = this.mouseHandler.consommerCransMolette();
        if (crans != 0) {
            this.player.changerArme(crans);
        }
        if (this.mouseHandler.isClicGauche()) {
            this.balles.addAll(this.player.getArme().tirer(this.player.getPointDeTir(), this.player.getAngleVisee()));
        }

        for (Balle balle : this.balles) {
            balle.update();
            toucher(balle);
        }
        this.balles.removeIf(balle -> !balle.isActive());
        // Les monstres tués disparaissent ; le joueur reste pour l'écran Game Over
        this.entities.removeIf(this::retirerSiMort);
    }

    /**
     * Prévient une entité morte qu'elle quitte le monde ; le joueur reste pour l'écran Game Over
     * @param entity l'entité à tester
     * @return true si l'entité doit être retirée de la liste
     */
    private boolean retirerSiMort(Entity entity) {
        if (entity == this.player || !entity.estMort()) {
            return false;
        }
        entity.retirerDuMonde();
        return true;
    }

    /**
     * Case où se trouve le centre de la hitbox du joueur
     * @return le sommet correspondant, ou null hors de la carte
     */
    private Sommet caseDuJoueur() {
        Rectangle hitbox = this.player.getHitbox();
        double centreX = this.player.getPosition().getX() + hitbox.x + hitbox.width / 2.0;
        double centreY = this.player.getPosition().getY() + hitbox.y + hitbox.height / 2.0;
        return this.graphe.GetSommet((int) Math.floor(centreY / GamePanel.TILE_SIZE), (int) Math.floor(centreX / GamePanel.TILE_SIZE));
    }

    /**
     * Arrête la balle si elle touche un mur, ou blesse le premier monstre qu'elle touche
     * @param balle la balle à tester
     */
    private void toucher(Balle balle) {
        double x = balle.getPosition().getX();
        double y = balle.getPosition().getY();
        if (!this.collisionChecker.estLibre(x, y)) {
            balle.desactiver();
            return;
        }
        for (Entity entity : this.entities) {
            if (entity == this.player || entity.estMort()) {
                continue;
            }
            Rectangle hitbox = entity.getHitbox();
            double gauche = entity.getPosition().getX() + hitbox.x;
            double haut = entity.getPosition().getY() + hitbox.y;
            if (x >= gauche && x < gauche + hitbox.width && y >= haut && y < haut + hitbox.height) {
                entity.subirDegats(balle.getDegats());
                balle.desactiver();
                return;
            }
        }
    }

    /**
     * Dessine le contenu du monde, avec une caméra centrée sur le joueur.
     * Seuls les tuiles, entités et balles visibles à l'écran sont dessinés.
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        g2.translate(-this.camera.getX(), -this.camera.getY());
        this.tileManager.render(g2, this.camera);
        int taille = GamePanel.TILE_SIZE;
        for (Entity entity : this.entities) {
            int x = (int) Math.round(entity.getPosition().getX());
            int y = (int) Math.round(entity.getPosition().getY());
            if (this.camera.estVisible(x, y - MARGE_BARRE, taille, taille + MARGE_BARRE)) {
                entity.render(g2);
            }
        }
        for (Balle balle : this.balles) {
            int x = (int) Math.round(balle.getPosition().getX());
            int y = (int) Math.round(balle.getPosition().getY());
            if (this.camera.estVisible(x - taille / 2, y - taille / 2, taille, taille)) {
                balle.render(g2);
            }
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
     * getter de la caméra
     * @return la Camera qui suit le joueur
     */
    public Camera getCamera() {
        return camera;
    }

    /**
     * getter de l'attribut graphe
     * @return un Graphe
     */
    public Graphe getGraphe() {
        return graphe;
    }
}