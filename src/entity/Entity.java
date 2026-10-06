package entity;

import main.GamePanel;
import java.awt.*;

/**
 * Classe abstraite des entités du jeu
 */
public abstract class Entity {
    private Vector2D position;
    private Vector2D velocity;
    private double speed;
    private GamePanel gamePanel;

    public Entity(Vector2D position, Vector2D velocity, double speed, GamePanel gamePanel) {
        this.position = position;
        this.velocity = velocity;
        this.speed = speed;
        this.gamePanel = gamePanel;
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
     * @param g l'objet à afficher
     */
    public abstract void render(Graphics g);
}
