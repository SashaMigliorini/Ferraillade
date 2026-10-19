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
    // Relative au coin haut-gauche du sprite : marges sur les côtés et le haut (tête), pieds alignés en bas
    private final Rectangle hitbox = new Rectangle(
            GamePanel.TILE_SIZE / 8,
            GamePanel.TILE_SIZE / 4,
            GamePanel.TILE_SIZE * 3 / 4,
            GamePanel.TILE_SIZE * 3 / 4
    );

    public Entity(Vector2D position, Vector2D velocity, double speed) {
        this.position = position;
        this.velocity = velocity;
        this.speed = speed;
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
     * Met à jour les informations de l'entité
     */
    public abstract void update();

    /**
     * Affiche l'entité à l'écran
     * @param g2 le contexte graphique 2D
     */
    public abstract void render(Graphics2D g2);
}