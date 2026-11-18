package ui;

import main.GamePanel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Petites croix vertes qui montent au-dessus d'une entité quand elle est soignée par une arme
 */
public class AnimationSoin {
    private static final Color CONTOUR = new Color(0x14, 0x3c, 0x1e);
    private static final Color CROIX = new Color(0x5a, 0xf0, 0x7a);
    // Durée de vie d'une croix, en images
    private static final int DUREE = 45;
    private static final int CROIX_PAR_SOIN = 3;

    // Une croix = {décalage horizontal en pixels, âge en images}
    private final List<int[]> croix = new ArrayList<>();

    /**
     * Lance quelques croix réparties au hasard sur la largeur d'une tuile
     */
    public void declencher() {
        ThreadLocalRandom aleatoire = ThreadLocalRandom.current();
        for (int i = 0; i < CROIX_PAR_SOIN; i++) {
            // Âge de départ négatif : les croix apparaissent l'une après l'autre
            croix.add(new int[]{aleatoire.nextInt(GamePanel.TILE_SIZE / 8, GamePanel.TILE_SIZE * 3 / 4), -i * 8});
        }
    }

    /**
     * Fait monter les croix et retire celles qui ont fini leur course
     */
    public void update() {
        for (int[] c : croix) {
            c[1]++;
        }
        croix.removeIf(c -> c[1] >= DUREE);
    }

    /**
     * Dessine les croix en coordonnées monde
     * @param g2 le contexte graphique 2D
     * @param x abscisse du coin haut-gauche du sprite soigné
     * @param y ordonnée du coin haut-gauche du sprite soigné
     */
    public void render(Graphics2D g2, int x, int y) {
        int p = GamePanel.TILE_SIZE / 16;
        for (int[] c : croix) {
            if (c[1] < 0) {
                continue;
            }
            // Montée d'une demi-tuile au total, arrondie à la grille des pixels d'art
            int cx = x + c[0];
            int cy = y + GamePanel.TILE_SIZE / 3 - c[1] * GamePanel.TILE_SIZE / 2 / DUREE / p * p;
            g2.setColor(CONTOUR);
            g2.fillRect(cx, cy - p, 3 * p, 5 * p);
            g2.fillRect(cx - p, cy, 5 * p, 3 * p);
            g2.setColor(CROIX);
            g2.fillRect(cx + p, cy, p, 3 * p);
            g2.fillRect(cx, cy + p, 3 * p, p);
        }
    }
}
