package ui;

import main.GamePanel;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Dessin d'une barre de vie en pixel art
 */
public final class BarreDeVie {
    private static final Color CONTOUR = new Color(0x1a, 0x0f, 0x0f);
    private static final Color FOND_VIDE = new Color(0x3d, 0x12, 0x12);
    private static final Color ROUGE = new Color(0xd8, 0x2a, 0x2a);
    private static final Color ROUGE_CLAIR = new Color(0xff, 0x7a, 0x6a);
    private static final Color ROUGE_SOMBRE = new Color(0x8e, 0x15, 0x15);

    private BarreDeVie() {}

    /**
     * Dessine une barre de vie : contour sombre, fond vide, remplissage rouge
     * avec un reflet clair en haut et une ombre en bas.
     * Le remplissage est arrondi à un multiple de GamePanel.SCALE pour rester aligné sur la grille de pixels.
     * @param g2 le contexte graphique 2D
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     * @param largeur largeur totale, contour compris
     * @param hauteur hauteur totale, contour compris (au moins 5 pixels d'art)
     * @param pv les points de vie actuels
     * @param pvMax les points de vie maximum
     */
    public static void dessiner(Graphics2D g2, int x, int y, int largeur, int hauteur, int pv, int pvMax) {
        int p = GamePanel.SCALE;
        int largeurInterieure = largeur - 2 * p;
        int hauteurInterieure = hauteur - 2 * p;

        g2.setColor(CONTOUR);
        g2.fillRect(x, y, largeur, hauteur);
        g2.setColor(FOND_VIDE);
        g2.fillRect(x + p, y + p, largeurInterieure, hauteurInterieure);

        // Arrondi au pixel d'art inférieur, mais une entité vivante garde toujours au moins un pixel
        int rempli = pvMax <= 0 ? 0 : (int) ((long) largeurInterieure * pv / pvMax) / p * p;
        if (pv > 0 && rempli == 0) {
            rempli = p;
        }
        if (rempli > 0) {
            g2.setColor(ROUGE);
            g2.fillRect(x + p, y + p, rempli, hauteurInterieure);
            g2.setColor(ROUGE_CLAIR);
            g2.fillRect(x + p, y + p, rempli, p);
            g2.setColor(ROUGE_SOMBRE);
            g2.fillRect(x + p, y + hauteur - 2 * p, rempli, p);
        }
    }
}
