package world;

import main.GamePanel;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;

/**
 * Onde circulaire laissée quelques images par l'explosion d'un bouclier mythique
 */
public class Explosion {
    private static final Color REMPLISSAGE = new Color(0xff, 0x8c, 0x1a, 70);
    private static final Color BORD = new Color(0xff, 0xc8, 0x50);
    private static final int DUREE = 18;

    private final double centreX;
    private final double centreY;
    private final double rayon;
    private int ecoule = 0;

    /**
     * @param centreX abscisse monde du centre
     * @param centreY ordonnée monde du centre
     * @param rayon le rayon final de l'onde, en pixels
     */
    public Explosion(double centreX, double centreY, double rayon) {
        this.centreX = centreX;
        this.centreY = centreY;
        this.rayon = rayon;
    }

    /**
     * Fait grandir l'onde d'une image
     */
    public void update() {
        ecoule++;
    }

    /**
     * Indique si l'onde est encore visible
     * @return false une fois sa durée écoulée
     */
    public boolean isActive() {
        return ecoule < DUREE;
    }

    /**
     * Dessine un disque orange qui s'étend jusqu'au rayon de l'explosion
     * @param g2 le contexte graphique 2D, en coordonnées monde
     */
    public void render(Graphics2D g2) {
        int r = (int) Math.round(rayon * Math.min(1.0, (ecoule + 1) * 2.0 / DUREE));
        int x = (int) Math.round(centreX) - r;
        int y = (int) Math.round(centreY) - r;
        g2.setColor(REMPLISSAGE);
        g2.fillOval(x, y, 2 * r, 2 * r);
        Stroke ancien = g2.getStroke();
        g2.setStroke(new BasicStroke(2 * GamePanel.SCALE));
        g2.setColor(BORD);
        g2.drawOval(x, y, 2 * r, 2 * r);
        g2.setStroke(ancien);
    }
}
