package entity;

import main.GamePanel;
import math.Vector2D;

import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Classe abstraite des entités du jeu
 */
public abstract class Entity {
    private Vector2D position;
    private Vector2D velocity;
    private double speed;
    private final int pvMax;
    private int pv;
    // Relative au coin haut-gauche du sprite : marges sur les côtés et le haut (tête), pieds alignés en bas
    private final Rectangle hitbox = new Rectangle(
            GamePanel.TILE_SIZE / 8,
            GamePanel.TILE_SIZE / 4,
            GamePanel.TILE_SIZE * 3 / 4,
            GamePanel.TILE_SIZE * 3 / 4
    );

    public Entity(Vector2D position, Vector2D velocity, double speed, int pvMax) {
        this.position = position;
        this.velocity = velocity;
        this.speed = speed;
        this.pvMax = pvMax;
        this.pv = pvMax;
    }

    /**
     * Getter des points de vie actuels de l'entité
     * @return les PV actuels, entre 0 et pvMax
     */
    public int getPv() {
        return pv;
    }

    /**
     * Getter des points de vie maximum de l'entité
     * @return les PV maximum
     */
    public int getPvMax() {
        return pvMax;
    }

    /**
     * Retire des points de vie à l'entité, sans descendre sous 0
     * @param degats le nombre de PV retirés (ignoré s'il est négatif)
     */
    public void subirDegats(int degats) {
        pv = Math.max(0, pv - Math.max(0, degats));
    }

    /**
     * Rend des points de vie à l'entité, sans dépasser pvMax
     * @param soin le nombre de PV rendus (ignoré s'il est négatif)
     */
    public void soigner(int soin) {
        pv = Math.min(pvMax, pv + Math.max(0, soin));
    }

    /**
     * Indique si l'entité n'a plus de points de vie
     * @return true si les PV sont à 0
     */
    public boolean estMort() {
        return pv <= 0;
    }

    /**
     * Getter de la position de l'entité
     * @return un vecteur
     */
    public Vector2D getPosition() {
        return position;
    }

    /**
     * Getter de la vélocité de l'entité
     * @return un vecteur
     */
    public Vector2D getVelocity() {
        return velocity;
    }

    /**
     * Getter de la vitesse de l'entité
     * @return un vecteur
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Getter de la hitbox de l'entité, relative à sa position
     * @return un Rectangle
     */
    public Rectangle getHitbox() {
        return hitbox;
    }

    /**
     * Déplace l'entité selon sa vélocité, normalisée et mise à l'échelle par sa vitesse
     */
    protected void move() {
        if (velocity.length() > 0) {
            velocity.normalize();
            velocity.multiply(speed);
            position.add(velocity);
        }
    }

    /**
     * Appelée quand l'entité est retirée du monde (ex. un monstre tué), pour libérer ce qu'elle tient.
     * Ne fait rien par défaut.
     */
    public void retirerDuMonde() {
    }

    /**
     * Met à jour les informations de l'entité
     */
    public abstract void update();

    /**
     * Affiche l'entité à l'écran
     * @param g2 le contexte graphique 2D
     */
    public abstract void render(Graphics2D g2);
}