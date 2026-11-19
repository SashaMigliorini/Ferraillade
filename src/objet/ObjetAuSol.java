package objet;

import entity.Player;
import graphe.Sommet;
import main.GamePanel;
import weapon.Rarete;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Classe abstraite des objets posés au sol (soins, armes) : le joueur les ramasse en marchant sur leur case.
 * Chaque objet fille définit quand il peut être ramassé et l'effet appliqué au joueur.
 */
public abstract class ObjetAuSol {
    // Un objet au sol fait une demi-case, comme une arme en main
    public static final int TAILLE = GamePanel.TILE_SIZE / 2;

    private final BufferedImage image;
    private final Sommet case_;

    /**
     * @param image le sprite de l'objet, déjà à la taille TAILLE
     * @param case_ la case de la carte où l'objet est posé
     */
    protected ObjetAuSol(BufferedImage image, Sommet case_) {
        this.image = image;
        this.case_ = case_;
    }

    /**
     * Getter de la case où l'objet est posé
     * @return le sommet de la carte
     */
    public Sommet getCase() {
        return case_;
    }

    /**
     * Indique si le joueur peut ramasser l'objet ; sinon l'objet reste au sol
     * @param player le joueur
     * @return true si l'objet peut être ramassé maintenant
     */
    public abstract boolean peutEtreRamassePar(Player player);

    /**
     * Applique l'effet de l'objet au joueur qui le ramasse
     * @param player le joueur
     */
    public abstract void appliquer(Player player);

    /**
     * Dessine l'objet au centre de sa case, en coordonnées monde
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        int x = case_.getCoordonnees().colonne() * GamePanel.TILE_SIZE + (GamePanel.TILE_SIZE - TAILLE) / 2;
        int y = case_.getCoordonnees().ligne() * GamePanel.TILE_SIZE + (GamePanel.TILE_SIZE - TAILLE) / 2;
        g2.drawImage(image, x, y, null);
    }

    /**
     * Dessine sous l'objet un halo aux couleurs de sa rareté (rien pour une rareté commune).
     * Le halo pulse doucement ; un objet mythique a en plus un rayon de lumière.
     * @param g2 le contexte graphique 2D, en coordonnées monde
     * @param rarete la rareté de l'objet
     */
    protected void dessinerHalo(Graphics2D g2, Rarete rarete) {
        if (rarete == Rarete.COMMUN) {
            return;
        }
        Color couleur = rarete.getCouleur();
        int p = GamePanel.TILE_SIZE / 16;
        int caseX = case_.getCoordonnees().colonne() * GamePanel.TILE_SIZE;
        int caseY = case_.getCoordonnees().ligne() * GamePanel.TILE_SIZE;
        int centreX = caseX + GamePanel.TILE_SIZE / 2;
        int centreY = caseY + GamePanel.TILE_SIZE / 2;
        if (rarete == Rarete.MYTHIQUE) {
            g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), 60));
            g2.fillRect(centreX - 3 * p, caseY - GamePanel.TILE_SIZE, 6 * p, GamePanel.TILE_SIZE * 3 / 2);
        }
        // Pulsation d'un pixel d'art, environ une fois par seconde
        int pulsation = (int) (System.currentTimeMillis() / 500 % 2) * p;
        int rayonX = 6 * p + pulsation;
        int rayonY = 3 * p + pulsation / 2;
        int basY = centreY + 3 * p;
        g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), 90));
        g2.fillOval(centreX - rayonX, basY - rayonY, 2 * rayonX, 2 * rayonY);
        g2.setColor(couleur);
        g2.drawOval(centreX - rayonX, basY - rayonY, 2 * rayonX, 2 * rayonY);
    }
}
