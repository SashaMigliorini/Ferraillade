package ui;

import main.GamePanel;
import weapon.Weapon;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Panneau du HUD qui présente l'arme tenue : son nom aux couleurs de sa rareté et, en dessous, en petit,
 * la rareté et l'effet éventuel. Les textes ne sont recalculés que lorsque l'arme sélectionnée change
 * (voir afficher), pas à chaque image.
 */
public class AffichageArme {
    private String nom;
    private String detail;
    private Color couleur;

    /**
     * @param arme l'arme tenue au départ (null accepté)
     */
    public AffichageArme(Weapon arme) {
        afficher(arme);
    }

    /**
     * Met à jour le panneau pour une nouvelle arme sélectionnée
     * @param arme l'arme désormais tenue, ou null si aucune arme n'est portée
     */
    public void afficher(Weapon arme) {
        if (arme == null) {
            this.nom = "AUCUNE ARME";
            this.detail = "";
            this.couleur = Color.GRAY;
            return;
        }
        this.nom = arme.getNom().toUpperCase();
        this.detail = arme.getRarete().getNom().toUpperCase()
                + (arme.getEffet() == null ? "" : "  " + arme.getEffet().getNom().toUpperCase());
        this.couleur = arme.getRarete().getCouleur();
    }

    /**
     * Dessine le panneau et ses deux lignes de texte, centrées. Doit être appelée en coordonnées écran.
     * @param g2 le contexte graphique 2D
     * @param x abscisse du coin haut-gauche du panneau
     * @param y ordonnée du coin haut-gauche du panneau
     * @param largeur largeur du panneau, bordure comprise
     * @param hauteur hauteur du panneau, bordure comprise
     */
    public void render(Graphics2D g2, int x, int y, int largeur, int hauteur) {
        int p = GamePanel.SCALE;
        int grandTexte = 2 * p;
        int petitTexte = p;
        int ecartLignes = 3 * p;
        Hud.dessinerPanneau(g2, x, y, largeur, hauteur);

        int hauteurTexte = PolicePixel.hauteur(grandTexte) + ecartLignes + PolicePixel.hauteur(petitTexte);
        int nomY = y + (hauteur - hauteurTexte) / 2;
        PolicePixel.dessiner(g2, nom, x + (largeur - PolicePixel.largeur(nom, grandTexte)) / 2, nomY, grandTexte, couleur);
        int detailY = nomY + PolicePixel.hauteur(grandTexte) + ecartLignes;
        PolicePixel.dessiner(g2, detail, x + (largeur - PolicePixel.largeur(detail, petitTexte)) / 2, detailY, petitTexte, couleur);
    }
}
