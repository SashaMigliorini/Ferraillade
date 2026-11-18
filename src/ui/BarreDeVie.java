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
    private static final Color TRAINEE = new Color(0xf5, 0xd0, 0x8a);

    private BarreDeVie() {}

    /**
     * Dessine une barre de vie sans traînée de dégâts
     * @param g2 le contexte graphique 2D
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     * @param largeur largeur totale, contour compris
     * @param hauteur hauteur totale, contour compris (au moins 5 pixels d'art)
     * @param pv les points de vie actuels
     * @param pvMax les points de vie maximum
     */
    public static void dessiner(Graphics2D g2, int x, int y, int largeur, int hauteur, int pv, int pvMax) {
        dessiner(g2, x, y, largeur, hauteur, pv, pvMax, pv);
    }

    /**
     * Dessine une barre de vie : contour sombre, fond vide, traînée claire des PV perdus,
     * puis remplissage rouge avec un reflet clair en haut et une ombre en bas.
     * Les largeurs sont arrondies à un multiple de GamePanel.SCALE pour rester alignées sur la grille de pixels.
     * @param g2 le contexte graphique 2D
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     * @param largeur largeur totale, contour compris
     * @param hauteur hauteur totale, contour compris (au moins 5 pixels d'art)
     * @param pv les points de vie actuels
     * @param pvMax les points de vie maximum
     * @param pvTrainee les PV affichés par la traînée (supérieurs à pv juste après des dégâts)
     */
    public static void dessiner(Graphics2D g2, int x, int y, int largeur, int hauteur, int pv, int pvMax, double pvTrainee) {
        int p = GamePanel.SCALE;
        int largeurInterieure = largeur - 2 * p;
        int hauteurInterieure = hauteur - 2 * p;

        g2.setColor(CONTOUR);
        g2.fillRect(x, y, largeur, hauteur);
        g2.setColor(FOND_VIDE);
        g2.fillRect(x + p, y + p, largeurInterieure, hauteurInterieure);

        int rempli = largeurRemplie(largeurInterieure, pv, pvMax);
        int trainee = largeurRemplie(largeurInterieure, pvTrainee, pvMax);
        if (trainee > rempli) {
            g2.setColor(TRAINEE);
            g2.fillRect(x + p + rempli, y + p, trainee - rempli, hauteurInterieure);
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

    /**
     * Calcule la largeur remplie, arrondie au pixel d'art inférieur ;
     * une valeur strictement positive garde toujours au moins un pixel
     * @param largeurInterieure la largeur disponible
     * @param pv les points de vie à représenter
     * @param pvMax les points de vie maximum
     * @return la largeur en pixels écran, multiple de GamePanel.SCALE
     */
    private static int largeurRemplie(int largeurInterieure, double pv, int pvMax) {
        int p = GamePanel.SCALE;
        if (pvMax <= 0 || pv <= 0) {
            return 0;
        }
        int rempli = (int) (largeurInterieure * Math.min(pv, pvMax) / pvMax) / p * p;
        return Math.max(rempli, p);
    }
}
