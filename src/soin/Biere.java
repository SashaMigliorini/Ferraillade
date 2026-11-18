package soin;

import entity.Player;
import graphe.Sommet;

/**
 * Bière : le remède de comptoir. Elle soigne plus qu'un pansement, mais petit à petit,
 * le temps de la descendre tranquillement.
 */
public class Biere extends ObjetSoin {
    private static final int SOIN = 4;
    // Un PV rendu toutes les 45 images (0,75 seconde) : 3 secondes pour toute la chope
    private static final int FRAMES_PAR_PV = 45;

    /**
     * @param case_ la case de la carte où la bière est posée
     */
    public Biere(Sommet case_) {
        super("Biere", "/res/soin/biere.png", case_);
    }

    /**
     * Rend SOIN PV progressivement, un toutes les FRAMES_PAR_PV images
     * @param player le joueur
     */
    @Override
    public void appliquer(Player player) {
        player.soignerProgressivement(SOIN, FRAMES_PAR_PV);
    }
}
