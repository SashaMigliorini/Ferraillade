package tile;

import java.awt.image.BufferedImage;

/**
 * Tuile de la carte : une image et un indicateur de collision
 */
public class Tile {
    private BufferedImage image;
    private boolean collision = false;

    /**
     * Getter de l'image de la tuile
     * @return une BufferedImage
     */
    public BufferedImage getImage() {
        return image;
    }

    /**
     * Setter de l'image de la tuile
     * @param image la nouvelle image
     */
    public void setImage(BufferedImage image) {
        this.image = image;
    }

    /**
     * Indique si la tuile est solide
     * @return true si les entités ne peuvent pas la traverser
     */
    public boolean isCollision() {
        return collision;
    }

    /**
     * Setter de la collision de la tuile
     * @param collision true pour rendre la tuile solide
     */
    public void setCollision(boolean collision) {
        this.collision = collision;
    }
}