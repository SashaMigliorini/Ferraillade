package entity;

import asset.AssetManager;
import input.KeyHandler;
import main.GamePanel;
import math.Vector2D;
import world.CollisionChecker;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Joueur contrôlé au clavier
 */
public class Player extends Entity {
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
    private final KeyHandler keyHandler;
    private final CollisionChecker collisionChecker;

    public Player(Vector2D position, Vector2D velocity, double speed, int pvMax, KeyHandler keyHandler, CollisionChecker collisionChecker) {
        super(position, velocity, speed, pvMax);
        this.keyHandler = keyHandler;
        this.collisionChecker = collisionChecker;
        this.getImage();
        this.direction = "up";
    }

    /**
     * Méthode qui attribue les images au Player
     */
    public void getImage() {
        upImage = AssetManager.getImage("/res/ferrailleur/ferrailleur_up_1.png");
        upImage2 = AssetManager.getImage("/res/ferrailleur/ferrailleur_up_2.png");
        downImage = AssetManager.getImage("/res/ferrailleur/ferrailleur_down_1.png");
        downImage2 = AssetManager.getImage("/res/ferrailleur/ferrailleur_down_2.png");
        leftImage = AssetManager.getImage("/res/ferrailleur/ferrailleur_left_1.png");
        leftImage2 = AssetManager.getImage("/res/ferrailleur/ferrailleur_left_2.png");
        rightImage = AssetManager.getImage("/res/ferrailleur/ferrailleur_right_1.png");
        rightImage2 = AssetManager.getImage("/res/ferrailleur/ferrailleur_right_2.png");
    }

    /**
     * Met à jour le joueur en fonction des touches pressées
     */
    @Override
    public void update() {
        Vector2D inputDirection = keyHandler.getDirection();
        double dx = inputDirection.getX();
        double dy = inputDirection.getY();

        if (dy < 0) {
            direction = "up";
        } else if (dy > 0) {
            direction = "down";
        } else if (dx < 0) {
            direction = "left";
        } else if (dx > 0) {
            direction = "right";
        }

        getVelocity().setVector2D(0, 0);
        if (dx != 0 || dy != 0) {
            // Glissement : si le déplacement complet est bloqué, on tente chaque axe séparément
            if (tryMove(dx, dy) || tryMove(dx, 0) || tryMove(0, dy)) {
                move();
            }

            spriteCounter++;
            if (spriteCounter > 12) {
                spriteNum = (spriteNum == 1) ? 2 : 1;
                spriteCounter = 0;
            }
        }
    }

    /**
     * Fixe la vélocité sur la direction donnée et vérifie que le déplacement est libre
     * @param dx composante horizontale de la direction
     * @param dy composante verticale de la direction
     * @return true si la position projetée ne touche aucune tuile solide
     */
    private boolean tryMove(double dx, double dy) {
        if (dx == 0 && dy == 0) {
            return false;
        }
        getVelocity().setVector2D(dx, dy);
        return collisionChecker.CheckCollision(this);
    }

    /**
     * Calcule et renvoie la position future théorique (N+1) selon la vélocité actuelle
     * sans modifier la position réelle de l'entité.
     *
     * @return un nouveau Vector2D représentant la coordonnée projetée
     */
    public Vector2D getNextPosition() {
        Vector2D dir = this.getVelocity().getVector2D();
        Vector2D nextPos = this.getPosition().getVector2D();
        if (dir.length() == 0) {
            return nextPos;
        }
        dir.normalize();
        dir.multiply(this.getSpeed());
        nextPos.add(dir);
        return nextPos;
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
    }
}
