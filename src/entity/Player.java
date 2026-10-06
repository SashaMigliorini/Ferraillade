package entity;

import main.GamePanel;
import main.KeyHandler;

import javax.imageio.ImageIO;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class Player extends Entity {
    private final KeyHandler keyHandler;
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

    public Player(Vector2D position, Vector2D velocity, double speed, GamePanel gamePanel, KeyHandler keyHandler) {
        super(position, velocity, speed, gamePanel);
        this.keyHandler = keyHandler;
        this.getImage();
        this.direction = "up";
    }

    /**
     * Méthode qui attribue les images au Player
     */
    public void getImage() {
        try {
            upImage = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/res/boy/boy_up_1.png")));
            upImage2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/res/boy/boy_up_2.png")));
            downImage = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/res/boy/boy_down_1.png")));
            downImage2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/res/boy/boy_down_2.png")));
            leftImage = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/res/boy/boy_left_1.png")));
            leftImage2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/res/boy/boy_left_2.png")));
            rightImage = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/res/boy/boy_right_1.png")));
            rightImage2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/res/boy/boy_right_2.png")));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update() {
        double dx = this.keyHandler.getRight() - this.keyHandler.getLeft();
        double dy = this.keyHandler.getDown() - this.keyHandler.getUp();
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
    public void render(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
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