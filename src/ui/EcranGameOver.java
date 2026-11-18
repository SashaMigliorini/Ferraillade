package ui;

import main.GamePanel;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Écran affiché par-dessus le jeu figé quand le joueur n'a plus de points de vie
 */
public final class EcranGameOver {
    private static final Color VOILE = new Color(0, 0, 0, 170);
    private static final Color ROUGE_TITRE = new Color(0xd8, 0x2a, 0x2a);
    private static final String TITRE = "GAME OVER";

    private EcranGameOver() {}

    /**
     * Dessine un voile sombre sur tout l'écran, le titre "GAME OVER" centré
     * et le compte à rebours avant la fermeture du jeu.
     * Doit être appelée en coordonnées écran, sans la translation de la caméra.
     * @param g2 le contexte graphique 2D
     * @param secondesRestantes les secondes restantes avant la fermeture
     */
    public static void render(Graphics2D g2, int secondesRestantes) {
        int p = GamePanel.SCALE;
        g2.setColor(VOILE);
        g2.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);

        int tailleTitre = 12 * p;
        int titreX = (GamePanel.SCREEN_WIDTH - PolicePixel.largeur(TITRE, tailleTitre)) / 2;
        int titreY = GamePanel.SCREEN_HEIGHT / 2 - PolicePixel.hauteur(tailleTitre);
        PolicePixel.dessiner(g2, TITRE, titreX, titreY, tailleTitre, ROUGE_TITRE);

        String sousTitre = "FERMETURE DANS " + secondesRestantes;
        int tailleSousTitre = 3 * p;
        int sousTitreX = (GamePanel.SCREEN_WIDTH - PolicePixel.largeur(sousTitre, tailleSousTitre)) / 2;
        int sousTitreY = titreY + PolicePixel.hauteur(tailleTitre) + 12 * p;
        PolicePixel.dessiner(g2, sousTitre, sousTitreX, sousTitreY, tailleSousTitre);
    }
}
