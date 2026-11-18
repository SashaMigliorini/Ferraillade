package weapon;

import main.GamePanel;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Arc électrique visible quelques images entre deux points du monde, laissé par une arme électrique
 */
public class Eclair {
    private static final Color HALO = new Color(0x28, 0x8c, 0xff);
    private static final Color COEUR = new Color(0xdc, 0xf5, 0xff);
    private static final int DUREE = 10;
    // Nombre de segments de la ligne brisée
    private static final int SEGMENTS = 6;

    private final double departX;
    private final double departY;
    private final double arriveeX;
    private final double arriveeY;
    private int restant = DUREE;

    /**
     * @param departX abscisse monde du point de départ
     * @param departY ordonnée monde du point de départ
     * @param arriveeX abscisse monde du point d'arrivée
     * @param arriveeY ordonnée monde du point d'arrivée
     */
    public Eclair(double departX, double departY, double arriveeX, double arriveeY) {
        this.departX = departX;
        this.departY = departY;
        this.arriveeX = arriveeX;
        this.arriveeY = arriveeY;
    }

    /**
     * Fait vieillir l'éclair d'une image
     */
    public void update() {
        restant--;
    }

    /**
     * Indique si l'éclair est encore visible
     * @return false une fois sa durée écoulée
     */
    public boolean isActive() {
        return restant > 0;
    }

    /**
     * Dessine une ligne brisée, redessinée au hasard à chaque image pour grésiller
     * @param g2 le contexte graphique 2D, en coordonnées monde
     */
    public void render(Graphics2D g2) {
        ThreadLocalRandom aleatoire = ThreadLocalRandom.current();
        int ecart = GamePanel.TILE_SIZE / 6;
        int[] xs = new int[SEGMENTS + 1];
        int[] ys = new int[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            double t = (double) i / SEGMENTS;
            // Extrémités fixes, points intermédiaires décalés au hasard
            int decalage = i == 0 || i == SEGMENTS ? 0 : aleatoire.nextInt(-ecart, ecart + 1);
            xs[i] = (int) Math.round(departX + (arriveeX - departX) * t) + decalage;
            ys[i] = (int) Math.round(departY + (arriveeY - departY) * t) - decalage;
        }
        Stroke ancien = g2.getStroke();
        g2.setStroke(new BasicStroke(3 * GamePanel.SCALE));
        g2.setColor(HALO);
        g2.drawPolyline(xs, ys, xs.length);
        g2.setStroke(new BasicStroke(GamePanel.SCALE));
        g2.setColor(COEUR);
        g2.drawPolyline(xs, ys, xs.length);
        g2.setStroke(ancien);
    }
}
