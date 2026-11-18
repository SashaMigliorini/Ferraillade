package input;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

/**
 * Classe qui gère la souris : position du curseur, clic gauche maintenu et molette
 */
public class MouseHandler extends MouseAdapter {
    // volatile : écrits par le thread Swing, lus par le thread du jeu
    private volatile boolean clicGauche;
    private volatile int x;
    private volatile int y;
    // Crans de molette accumulés depuis la dernière lecture (l'événement arrive sur le thread Swing)
    private int cransMolette;

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            this.clicGauche = true;
        }
        majPosition(e);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            this.clicGauche = false;
        }
        majPosition(e);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        majPosition(e);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        majPosition(e);
    }

    @Override
    public synchronized void mouseWheelMoved(MouseWheelEvent e) {
        this.cransMolette += e.getWheelRotation();
    }

    /**
     * Renvoie les crans de molette tournés depuis le dernier appel, puis les remet à zéro
     * @return le nombre de crans (positif vers le bas, négatif vers le haut)
     */
    public synchronized int consommerCransMolette() {
        int crans = this.cransMolette;
        this.cransMolette = 0;
        return crans;
    }

    /**
     * Mémorise la position du curseur
     * @param e l'événement souris
     */
    private void majPosition(MouseEvent e) {
        this.x = e.getX();
        this.y = e.getY();
    }

    /**
     * Indique si le clic gauche est maintenu
     * @return true si le bouton gauche est enfoncé
     */
    public boolean isClicGauche() {
        return clicGauche;
    }

    /**
     * Renvoie l'abscisse du curseur, en coordonnées écran
     * @return x en pixels
     */
    public int getX() {
        return x;
    }

    /**
     * Renvoie l'ordonnée du curseur, en coordonnées écran
     * @return y en pixels
     */
    public int getY() {
        return y;
    }
}
