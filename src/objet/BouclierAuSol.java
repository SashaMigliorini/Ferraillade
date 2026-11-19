package objet;

import asset.AssetManager;
import entity.Player;
import graphe.Sommet;
import inventaire.Bouclier;

import java.awt.Graphics2D;

/**
 * Bouclier posé au sol, sorti d'un coffre : le joueur le ramasse en marchant dessus s'il lui reste
 * une place (case de bouclier vide ou sac). Un halo aux couleurs de sa rareté l'entoure.
 */
public class BouclierAuSol extends ObjetAuSol {
    private final Bouclier bouclier;

    /**
     * @param bouclier le bouclier posé
     * @param case_ la case de la carte où le bouclier est posé
     */
    public BouclierAuSol(Bouclier bouclier, Sommet case_) {
        super(AssetManager.getImage(bouclier.getCheminImage(), TAILLE, TAILLE), case_);
        this.bouclier = bouclier;
    }

    /**
     * Getter du bouclier posé
     * @return le bouclier
     */
    public Bouclier getBouclier() {
        return bouclier;
    }

    /**
     * Le bouclier reste au sol si l'inventaire n'a plus de place pour lui
     * @param player le joueur
     * @return true si le joueur est vivant et peut ranger le bouclier
     */
    @Override
    public boolean peutEtreRamassePar(Player player) {
        return !player.estMort() && player.veutBouclier();
    }

    /**
     * Dessine le halo de rareté sous le bouclier, puis le bouclier
     * @param g2 le contexte graphique 2D, en coordonnées monde
     */
    @Override
    public void render(Graphics2D g2) {
        dessinerHalo(g2, bouclier.getRarete());
        super.render(g2);
    }

    /**
     * Range le bouclier dans l'inventaire du joueur (porté si sa case est vide, sinon dans le sac)
     * @param player le joueur
     */
    @Override
    public void appliquer(Player player) {
        player.ajouterBouclier(bouclier);
    }
}
