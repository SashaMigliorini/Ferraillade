package entity;

import algoparcour.AStar;
import asset.AssetManager;
import graphe.Graphe;
import graphe.Sommet;
import main.GamePanel;
import math.Vector2D;
import ui.BarreDeVie;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Monstre ennemi du joueur
 */
public class Monstre extends Entity {
    // PV retirés au joueur à chaque attaque
    private static final int DEGATS = 1;
    // Nombre de frames entre deux attaques (60 = 1 seconde)
    private static final int DELAI_ATTAQUE = 60;
    private BufferedImage upImage;
    private BufferedImage downImage;
    private BufferedImage leftImage;
    private BufferedImage rightImage;
    private BufferedImage upImage2;
    private BufferedImage downImage2;
    private BufferedImage leftImage2;
    private BufferedImage rightImage2;
    private String direction;
    private int spriteCounter = 0;
    private int spriteNum = 1;
    private final Graphe graphe;
    private final Player player;
    // Prochaine case à atteindre, null quand le monstre est posé sur une case
    private Sommet cible;
    // Frames restantes avant de pouvoir attaquer à nouveau
    private int recharge = 0;

    public Monstre(Vector2D position, Vector2D velocity, double speed, int pvMax, Graphe graphe, Player player) {
        super(position, velocity, speed, pvMax);
        this.graphe = graphe;
        this.player = player;
        this.getImage();
        this.direction = "down";
    }

    /**
     * Méthode qui attribue les images au Monstre
     */
    public void getImage() {
        upImage = AssetManager.getImage("/res/monstre/monstre_up_1.png");
        upImage2 = AssetManager.getImage("/res/monstre/monstre_up_2.png");
        downImage = AssetManager.getImage("/res/monstre/monstre_down_1.png");
        downImage2 = AssetManager.getImage("/res/monstre/monstre_down_2.png");
        leftImage = AssetManager.getImage("/res/monstre/monstre_left_1.png");
        leftImage2 = AssetManager.getImage("/res/monstre/monstre_left_2.png");
        rightImage = AssetManager.getImage("/res/monstre/monstre_right_1.png");
        rightImage2 = AssetManager.getImage("/res/monstre/monstre_right_2.png");
    }

    /**
     * Déplace le monstre case par case vers le joueur, en suivant le chemin calculé par A*
     */
    @Override
    public void update() {
        attaquer();

        // Le chemin n'est recalculé qu'une fois la case cible atteinte : le monstre reste aligné sur la grille
        if (cible == null) {
            Sommet depart = graphe.GetSommet(caseDe(getPosition().getY()), caseDe(getPosition().getX()));
            Sommet arrivee = graphe.GetSommet(caseDuJoueur(true), caseDuJoueur(false));
            if (depart == null || arrivee == null) {
                return;
            }
            List<Sommet> chemin = AStar.chercherChemin(depart, arrivee);
            if (chemin.isEmpty()) {
                return;
            }
            cible = chemin.get(0);
        }

        double cibleX = cible.getCoordonnees().colonne() * GamePanel.TILE_SIZE;
        double cibleY = cible.getCoordonnees().ligne() * GamePanel.TILE_SIZE;
        double dx = cibleX - getPosition().getX();
        double dy = cibleY - getPosition().getY();

        if (dy < 0) {
            direction = "up";
        } else if (dy > 0) {
            direction = "down";
        } else if (dx < 0) {
            direction = "left";
        } else if (dx > 0) {
            direction = "right";
        }

        // Dernier pas plus court que la vitesse : on se pose exactement sur la case
        if (Math.abs(dx) + Math.abs(dy) <= getSpeed()) {
            getPosition().setVector2D(cibleX, cibleY);
            cible = null;
        } else {
            getVelocity().setVector2D(dx, dy);
            move();
        }

        spriteCounter++;
        if (spriteCounter > 12) {
            spriteNum = (spriteNum == 1) ? 2 : 1;
            spriteCounter = 0;
        }
    }

    /**
     * Retire des PV au joueur si sa hitbox touche celle du monstre,
     * au plus une fois toutes les DELAI_ATTAQUE frames
     */
    public void attaquer() {
        if (recharge > 0) {
            recharge--;
            return;
        }
        if (player.estMort() || !toucheJoueur()) {
            return;
        }
        player.subirDegats(DEGATS);
        recharge = DELAI_ATTAQUE;
    }

    /**
     * Indique si les hitbox du monstre et du joueur se chevauchent, en coordonnées monde
     * @return true si les deux hitbox se touchent
     */
    private boolean toucheJoueur() {
        Rectangle moi = new Rectangle(getHitbox());
        moi.translate((int) Math.round(getPosition().getX()), (int) Math.round(getPosition().getY()));
        Rectangle lui = new Rectangle(player.getHitbox());
        lui.translate((int) Math.round(player.getPosition().getX()), (int) Math.round(player.getPosition().getY()));
        return moi.intersects(lui);
    }

    /**
     * Convertit une coordonnée en pixels en indice de case
     * @param pixel la coordonnée en pixels
     * @return l'indice de la case la plus proche
     */
    private int caseDe(double pixel) {
        return (int) Math.round(pixel / GamePanel.TILE_SIZE);
    }

    /**
     * Calcule la case où se trouve le centre de la hitbox du joueur
     * @param ligne true pour la ligne, false pour la colonne
     * @return l'indice de la ligne ou de la colonne
     */
    private int caseDuJoueur(boolean ligne) {
        Rectangle hitbox = player.getHitbox();
        double centre = ligne
                ? player.getPosition().getY() + hitbox.y + hitbox.height / 2.0
                : player.getPosition().getX() + hitbox.x + hitbox.width / 2.0;
        return (int) Math.floor(centre / GamePanel.TILE_SIZE);
    }

    @Override
    public void render(Graphics2D g2d) {
        int screenX = (int) Math.round(getPosition().getX());
        int screenY = (int) Math.round(getPosition().getY());

        BufferedImage currentImage = switch (direction) {
            case "up" -> (spriteNum == 1) ? upImage : upImage2;
            case "down" -> (spriteNum == 1) ? downImage : downImage2;
            case "left" -> (spriteNum == 1) ? leftImage : leftImage2;
            case "right" -> (spriteNum == 1) ? rightImage : rightImage2;
            default -> null;
        };

        if (currentImage != null) {
            g2d.drawImage(currentImage, screenX, screenY, GamePanel.TILE_SIZE, GamePanel.TILE_SIZE, null);
        }

        // Petite barre au-dessus de la tête, aussi large que la hitbox
        int p = GamePanel.SCALE;
        BarreDeVie.dessiner(g2d, screenX + getHitbox().x, screenY - 4 * p, getHitbox().width, 5 * p, getPv(), getPvMax());
    }
}
