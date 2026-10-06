package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Classe qui récupère la touche pressée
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
        if(code == KeyEvent.VK_Z){
            this.up = true;
        }
        if(code == KeyEvent.VK_S){
            this.down = true;
        }
        if(code == KeyEvent.VK_Q){
            this.left = true;
        }
        if(code == KeyEvent.VK_D){
            this.right = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if(code == KeyEvent.VK_Z){
            this.up = false;
        }
        if(code == KeyEvent.VK_S){
            this.down = false;
        }
        if(code == KeyEvent.VK_Q){
            this.left = false;
        }
        if(code == KeyEvent.VK_D){
            this.right = false;
        }
    }

    /**
     * Renvoie l'état de la touche monté
      * @return true ou false
     */
    public int getUp(){
        return up ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche bas
     * @return true ou false
     */
    public int getDown(){
        return down ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche gauche
     * @return true ou false
     */
    public int getLeft(){
        return left ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche droite
     * @return true ou false
     */
    public int getRight(){
        return right ? 1 : 0;
    }
}
