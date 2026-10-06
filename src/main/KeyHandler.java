package main;

import entity.Vector2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Classe qui gère la touche pressée
 */
public class KeyHandler implements KeyListener {
    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_Z) {
            this.up = true;
        }
        if (code == KeyEvent.VK_S) {
            this.down = true;
        }
        if (code == KeyEvent.VK_Q) {
            this.left = true;
        }
        if (code == KeyEvent.VK_D) {
            this.right = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_Z) {
            this.up = false;
        }
        if (code == KeyEvent.VK_S) {
            this.down = false;
        }
        if (code == KeyEvent.VK_Q) {
            this.left = false;
        }
        if (code == KeyEvent.VK_D) {
            this.right = false;
        }
    }

    /**
     * Calcule et renvoie le vecteur de direction issu des touches pressées
     * @return un Vector2D représentant la direction voulue
     */
    public Vector2D getDirection() {
        double dx = getRight() - getLeft();
        double dy = getDown() - getUp();
        return new Vector2D(dx, dy);
    }

    /**
     * Renvoie l'état de la touche montée
     * @return 1 si pressée, sinon 0
     */
    public int getUp() {
        return up ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche bas
     * @return 1 si pressée, sinon 0
     */
    public int getDown() {
        return down ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche gauche
     * @return 1 si pressée, sinon 0
     */
    public int getLeft() {
        return left ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche droite
     * @return 1 si pressée, sinon 0
     */
    public int getRight() {
        return right ? 1 : 0;
    }
}