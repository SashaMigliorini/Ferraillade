package objet;

import entity.Player;
import graphe.Sommet;
import main.GamePanel;
import weapon.Rarete;
import weapon.Weapon;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Arme posée au sol, sortie d'un coffre : le joueur la ramasse en marchant dessus, s'il ne l'a pas déjà
 * (ou seulement dans une rareté inférieure). Un halo aux couleurs de sa rareté l'entoure.
 */
public class ArmeAuSol extends ObjetAuSol {
    private final Weapon arme;

    /**
     * @param arme l'arme posée
     * @param case_ la case de la carte où l'arme est posée
     */
    public ArmeAuSol(Weapon arme, Sommet case_) {
        super(arme.getImage(), case_);
        this.arme = arme;
    }

    /**
     * Le joueur ne ramasse pas une arme qu'il possède déjà dans une rareté égale ou supérieure : elle reste au sol
     * @param player le joueur
     * @return true si le joueur est vivant et que l'arme est nouvelle ou plus rare que la sienne
     */
    @Override
    public boolean peutEtreRamassePar(Player player) {
        return !player.estMort() && player.veutArme(arme);
    }

    /**
     * Dessine le halo de rareté sous l'arme (sauf commune), puis l'arme.
     * Le halo pulse doucement ; une arme mythique a en plus un rayon de lumière.
     * @param g2 le contexte graphique 2D, en coordonnées monde
     */
    @Override
    public void render(Graphics2D g2) {
        Rarete rarete = arme.getRarete();
        if (rarete != Rarete.COMMUN) {
            Color couleur = rarete.getCouleur();
            int p = GamePanel.TILE_SIZE / 16;
            int caseX = getCase().getCoordonnees().colonne() * GamePanel.TILE_SIZE;
            int caseY = getCase().getCoordonnees().ligne() * GamePanel.TILE_SIZE;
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
        super.render(g2);
    }

    /**
     * Ajoute l'arme à l'inventaire du joueur et la lui met en main
     * @param player le joueur
     */
    @Override
    public void appliquer(Player player) {
        player.ajouterArme(arme);
    }
}
