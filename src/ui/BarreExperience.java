package ui;

import entity.Progression;
import main.GamePanel;

import java.awt.Graphics2D;

/**
 * Barre d'expérience centrée en bas de l'écran : elle se remplit avec l'expérience gagnée dans le niveau actuel
 * (vide au palier tout juste atteint, pleine juste avant le niveau suivant, et pleine au niveau 80),
 * surmontée du texte "Level : x".
 */
public class BarreExperience {
    // Précision du remplissage transmis à BarreDeVie, qui travaille en entiers
    private static final int GRADUATIONS = 1000;
    private static final int LARGEUR = 10 * GamePanel.TILE_SIZE;

    private final Progression progression;

    /**
     * @param progression la progression du joueur, lue à chaque image
     */
    public BarreExperience(Progression progression) {
        this.progression = progression;
    }

    /**
     * Dessine le panneau, le niveau et la barre en bas de l'écran. Doit être appelée en coordonnées écran.
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        int p = GamePanel.SCALE;
        int tailleTexte = 2 * p;
        int hauteurBarre = 8 * p;
        int bord = 3 * p;
        int ecart = 3 * p;
        int marge = 8 * p;

        int hauteurPanneau = bord + PolicePixel.hauteur(tailleTexte) + ecart + hauteurBarre + bord;
        int largeurPanneau = LARGEUR + 2 * bord;
        int panneauX = (GamePanel.SCREEN_WIDTH - largeurPanneau) / 2;
        int panneauY = GamePanel.SCREEN_HEIGHT - marge - hauteurPanneau;
        Hud.dessinerPanneau(g2, panneauX, panneauY, largeurPanneau, hauteurPanneau);

        String texte = "Level : " + progression.getNiveau();
        int texteX = (GamePanel.SCREEN_WIDTH - PolicePixel.largeur(texte, tailleTexte)) / 2;
        PolicePixel.dessiner(g2, texte, texteX, panneauY + bord, tailleTexte);

        int rempli = (int) (progression.getAvancementNiveau() * GRADUATIONS);
        int barreY = panneauY + bord + PolicePixel.hauteur(tailleTexte) + ecart;
        BarreDeVie.dessiner(g2, panneauX + bord, barreY, LARGEUR, hauteurBarre,
                rempli, GRADUATIONS, rempli, BarreDeVie.Teinte.EXPERIENCE);
    }
}
