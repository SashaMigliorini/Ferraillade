package ui;

import main.GamePanel;

import java.awt.Graphics2D;

/**
 * Mesure le nombre d'images réellement affichées par seconde et l'affiche en haut à droite de l'écran
 */
public class CompteurFps {
    private static final long UNE_SECONDE = 1_000_000_000L;

    private long debutMesure = System.nanoTime();
    private int imagesDepuisDebut = 0;
    // Texte mis en cache : il ne change qu'une fois par seconde
    private String texte = "FPS 0";

    /**
     * Compte une image affichée ; à appeler après chaque rendu
     */
    public void compterImage() {
        imagesDepuisDebut++;
        long maintenant = System.nanoTime();
        if (maintenant - debutMesure >= UNE_SECONDE) {
            texte = "FPS " + imagesDepuisDebut;
            imagesDepuisDebut = 0;
            debutMesure = maintenant;
        }
    }

    /**
     * Dessine "FPS n" en haut à droite. Doit être appelée en coordonnées écran.
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        int taille = 2 * GamePanel.SCALE;
        int marge = 8 * GamePanel.SCALE;
        PolicePixel.dessiner(g2, texte, GamePanel.SCREEN_WIDTH - marge - PolicePixel.largeur(texte, taille), marge, taille);
    }
}
