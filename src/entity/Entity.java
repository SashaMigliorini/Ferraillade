package entity;

import java.awt.Graphics2D;

/**
 * Classe abstraite des entités du jeu
 */
public abstract class Entity {
    private Vector2D position;
    private Vector2D velocity;
    private double speed;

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
     * Met à jour les informations de l'entité
     */
    public abstract void update();

    /**
     * Affiche l'entité à l'écran
     * @param g2 le contexte graphique 2D
     */
    public abstract void render(Graphics2D g2);
}