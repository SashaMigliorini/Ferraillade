package objet;

import entity.Player;
import graphe.Sommet;
import main.GamePanel;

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
}
