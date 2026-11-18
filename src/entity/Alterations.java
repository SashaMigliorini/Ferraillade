package entity;

import main.GamePanel;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Altérations d'état d'une entité, infligées par les armes élémentaires :
 * la brûlure (feu) et la corrosion (acide), qui retirent des PV sur la durée.
 * L'acide ralentit en plus l'entité. Toucher à nouveau relance la durée sans cumuler.
 */
public class Alterations {
    private static final int FRAMES_BRULURE = 120;
    // Un PV perdu toutes les 30 images de brûlure (4 PV en 2 secondes)
    private static final int FRAMES_PAR_DEGAT_BRULURE = 30;
    private static final int FRAMES_ACIDE = 180;
    // Un PV perdu toutes les 60 images de corrosion (3 PV en 3 secondes)
    private static final int FRAMES_PAR_DEGAT_ACIDE = 60;
    private static final double RALENTISSEMENT_ACIDE = 0.5;

    private static final Color CONTOUR_FLAMME = new Color(0x8c, 0x1e, 0x0a);
    private static final Color CONTOUR_ACIDE = new Color(0x14, 0x32, 0x0f);
    private static final Color FLAMME = new Color(0xff, 0x7a, 0x1a);
    private static final Color FLAMME_COEUR = new Color(0xff, 0xe0, 0x60);
    private static final Color ACIDE = new Color(0x8c, 0xe6, 0x3c);
    private static final Color ACIDE_SOMBRE = new Color(0x3c, 0x8c, 0x28);

    // Images de brûlure et de corrosion restantes
    private int brulure = 0;
    private int acide = 0;
    // Compteur d'images, pour animer les flammes et les gouttes
    private int horloge = 0;

    /**
     * Enflamme l'entité, ou relance la brûlure en cours
     */
    public void enflammer() {
        brulure = FRAMES_BRULURE;
    }

    /**
     * Couvre l'entité d'acide, ou relance la corrosion en cours
     */
    public void ronger() {
        acide = FRAMES_ACIDE;
    }

    /**
     * Fait avancer les altérations d'une image
     * @return les PV que l'entité perd à cette image
     */
    public int update() {
        horloge++;
        int degats = 0;
        if (brulure > 0) {
            brulure--;
            if (brulure % FRAMES_PAR_DEGAT_BRULURE == 0) {
                degats++;
            }
        }
        if (acide > 0) {
            acide--;
            if (acide % FRAMES_PAR_DEGAT_ACIDE == 0) {
                degats++;
            }
        }
        return degats;
    }

    /**
     * Facteur appliqué à la vitesse de l'entité
     * @return 0,5 sous l'effet de l'acide, 1 sinon
     */
    public double facteurVitesse() {
        return acide > 0 ? RALENTISSEMENT_ACIDE : 1.0;
    }

    /**
     * Dessine les flammes et les gouttes d'acide par-dessus le sprite de l'entité
     * @param g2 le contexte graphique 2D, en coordonnées monde
     * @param x abscisse du coin haut-gauche du sprite
     * @param y ordonnée du coin haut-gauche du sprite
     * @param taille côté du sprite en pixels
     */
    public void render(Graphics2D g2, int x, int y, int taille) {
        int p = GamePanel.TILE_SIZE / 16;
        if (brulure > 0) {
            // Trois flammes posées au bas du sprite, qui grandissent et rapetissent en décalé
            int base = y + taille * 7 / 8;
            for (int i = 0; i < 3; i++) {
                // Corps de 3 pixels d'art de large, surmonté d'une pointe d'un pixel ; la hauteur vacille
                int hauteur = (3 + (horloge / 5 + i * 2) % 3) * p;
                int fx = x + taille * (i + 1) / 4 - 3 * p / 2;
                int fy = base - hauteur;
                g2.setColor(CONTOUR_FLAMME);
                g2.fillRect(fx, base - p, 3 * p, p);
                g2.setColor(FLAMME);
                g2.fillRect(fx, fy, 3 * p, hauteur - p);
                g2.fillRect(fx + p, fy - 2 * p, p, 2 * p);
                g2.setColor(FLAMME_COEUR);
                g2.fillRect(fx + p, fy + p, p, hauteur - 2 * p);
            }
        }
        if (acide > 0) {
            // Grosses gouttes qui coulent le long du sprite puis recommencent en haut
            for (int i = 0; i < 3; i++) {
                int course = taille * 5 / 8;
                int gy = y + taille / 8 + (horloge + i * course / 3) % course / p * p;
                int gx = x + taille * (2 * i + 1) / 6 - p;
                g2.setColor(CONTOUR_ACIDE);
                g2.fillRect(gx - p, gy, 4 * p, 3 * p);
                g2.fillRect(gx, gy - p, 2 * p, 5 * p);
                g2.setColor(ACIDE_SOMBRE);
                g2.fillRect(gx, gy, 2 * p, 3 * p);
                g2.setColor(ACIDE);
                g2.fillRect(gx, gy, p, 2 * p);
            }
        }
    }
}
