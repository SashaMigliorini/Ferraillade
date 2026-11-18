package world;

import entity.Entity;
import main.GamePanel;

/**
 * Caméra : position monde du coin haut-gauche de l'écran, et test de visibilité
 * pour ne dessiner que ce qui apparaît réellement à l'écran
 */
public class Camera {
    private int x;
    private int y;

    /**
     * Centre la caméra sur une entité (son sprite est au milieu de l'écran)
     * @param entity l'entité à suivre
     */
    public void centrerSur(Entity entity) {
        x = (int) Math.round(entity.getPosition().getX()) - (GamePanel.SCREEN_WIDTH - GamePanel.TILE_SIZE) / 2;
        y = (int) Math.round(entity.getPosition().getY()) - (GamePanel.SCREEN_HEIGHT - GamePanel.TILE_SIZE) / 2;
    }

    /**
     * Getter de l'abscisse monde du bord gauche de l'écran
     * @return x en pixels
     */
    public int getX() {
        return x;
    }

    /**
     * Getter de l'ordonnée monde du bord haut de l'écran
     * @return y en pixels
     */
    public int getY() {
        return y;
    }

    /**
     * Indique si un rectangle du monde touche l'écran
     * @param mondeX abscisse monde du coin haut-gauche
     * @param mondeY ordonnée monde du coin haut-gauche
     * @param largeur largeur en pixels
     * @param hauteur hauteur en pixels
     * @return true si au moins un pixel du rectangle est à l'écran
     */
    public boolean estVisible(int mondeX, int mondeY, int largeur, int hauteur) {
        return mondeX + largeur > x && mondeX < x + GamePanel.SCREEN_WIDTH
                && mondeY + hauteur > y && mondeY < y + GamePanel.SCREEN_HEIGHT;
    }
}
