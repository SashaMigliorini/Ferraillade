package ui;

import entity.Player;
import main.GamePanel;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Interface fixe à l'écran : santé du joueur en haut à gauche et, en dessous, le nom de l'arme tenue
 */
public class Hud {
    private static final Color BORD_PANNEAU = new Color(0x8a, 0x6a, 0x4a);
    private static final Color FOND_PANNEAU = new Color(0x22, 0x18, 0x14);
    private static final String LIBELLE = "PV";
    // PV retirés à la traînée de dégâts à chaque image (1 PV en environ 30 images)
    private static final double VITESSE_TRAINEE = 1.0 / 30;

    private final Player player;
    // PV affichés par la traînée : rattrapent progressivement les PV réels après des dégâts
    private double pvTrainee;

    public Hud(Player player) {
        this.player = player;
        this.pvTrainee = player.getPv();
    }

    /**
     * Dessine le panneau de santé : libellé "PV", grande barre de vie et compteur "pv/pvMax".
     * Doit être appelée en coordonnées écran, sans la translation de la caméra.
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        int p = GamePanel.SCALE;
        int taillePixelTexte = 2 * p;
        int marge = 8 * p;
        int largeurBarre = 120 * p;
        int hauteurBarre = 16 * p;
        int texteY = marge + (hauteurBarre - PolicePixel.hauteur(taillePixelTexte)) / 2;
        int barreX = marge + PolicePixel.largeur(LIBELLE, taillePixelTexte) + 4 * p;

        // Panneau de fond pour rester lisible sur n'importe quelle tuile : bordure claire puis fond sombre
        int bord = 3 * p;
        int panneauLargeur = barreX + largeurBarre + bord - (marge - bord);
        int panneauHauteur = hauteurBarre + 2 * bord;
        dessinerPanneau(g2, marge - bord, marge - bord, panneauLargeur, panneauHauteur);

        PolicePixel.dessiner(g2, LIBELLE, marge, texteY, taillePixelTexte);
        // La traînée descend doucement vers les PV réels, mais suit un soin immédiatement
        pvTrainee = Math.max(player.getPv(), pvTrainee - VITESSE_TRAINEE);
        BarreDeVie.dessiner(g2, barreX, marge, largeurBarre, hauteurBarre, player.getPv(), player.getPvMax(), pvTrainee);

        String compteur = player.getPv() + "/" + player.getPvMax();
        int texteX = barreX + (largeurBarre - PolicePixel.largeur(compteur, taillePixelTexte)) / 2;
        PolicePixel.dessiner(g2, compteur, texteX, texteY, taillePixelTexte);

        // Panneau de l'arme, collé sous celui de la santé et aussi large que lui
        String nomArme = player.getArme().getNom().toUpperCase();
        int armeY = marge - bord + panneauHauteur + 2 * p;
        dessinerPanneau(g2, marge - bord, armeY, panneauLargeur, panneauHauteur);
        int nomX = marge - bord + (panneauLargeur - PolicePixel.largeur(nomArme, taillePixelTexte)) / 2;
        int nomY = armeY + (panneauHauteur - PolicePixel.hauteur(taillePixelTexte)) / 2;
        PolicePixel.dessiner(g2, nomArme, nomX, nomY, taillePixelTexte);
    }

    /**
     * Dessine un panneau de fond pour rester lisible sur n'importe quelle tuile : bordure claire puis fond sombre
     * @param g2 le contexte graphique 2D
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     * @param largeur largeur totale, bordure comprise
     * @param hauteur hauteur totale, bordure comprise
     */
    private void dessinerPanneau(Graphics2D g2, int x, int y, int largeur, int hauteur) {
        int p = GamePanel.SCALE;
        g2.setColor(BORD_PANNEAU);
        g2.fillRect(x, y, largeur, hauteur);
        g2.setColor(FOND_PANNEAU);
        g2.fillRect(x + p, y + p, largeur - 2 * p, hauteur - 2 * p);
    }
}
