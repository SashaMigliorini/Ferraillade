package entity;

import main.AssetManager;
import main.GamePanel;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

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

    public Player(Vector2D position, Vector2D velocity, double speed) {
        super(position, velocity, speed);
        this.getImage();
        this.direction = "up";
    }

    /**
     * Méthode qui attribue les images au Player
     */
    public void getImage() {
        upImage = AssetManager.getImage("/res/boy/boy_up_1.png");
        upImage2 = AssetManager.getImage("/res/boy/boy_up_2.png");
        downImage = AssetManager.getImage("/res/boy/boy_down_1.png");
        downImage2 = AssetManager.getImage("/res/boy/boy_down_2.png");
        leftImage = AssetManager.getImage("/res/boy/boy_left_1.png");
        leftImage2 = AssetManager.getImage("/res/boy/boy_left_2.png");
        rightImage = AssetManager.getImage("/res/boy/boy_right_1.png");
        rightImage2 = AssetManager.getImage("/res/boy/boy_right_2.png");
    }

    @Override
    public void update() {

    }

    /**
     * Met à jour le joueur en fonction du vecteur de direction fourni
     * @param inputDirection vecteur de direction (dx, dy)
     */
    public void update(Vector2D inputDirection) {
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

        Vector2D vel = getVelocity();
        vel.setVector2D(dx, dy);

        if (vel.length() > 0) {
            vel.normalize();
            vel.multiply(getSpeed());
            getPosition().add(vel);

            spriteCounter++;
            if (spriteCounter > 12) {
                spriteNum = (spriteNum == 1) ? 2 : 1;
                spriteCounter = 0;
            }
        }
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