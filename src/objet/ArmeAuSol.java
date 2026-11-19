package objet;

import entity.Player;
import graphe.Sommet;
import weapon.Weapon;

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
     * Getter de l'arme posée
     * @return l'arme
     */
    public Weapon getArme() {
        return arme;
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
     * Dessine le halo de rareté sous l'arme, puis l'arme
     * @param g2 le contexte graphique 2D, en coordonnées monde
     */
    @Override
    public void render(Graphics2D g2) {
        dessinerHalo(g2, arme.getRarete());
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
