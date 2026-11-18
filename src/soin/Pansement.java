package soin;

import entity.Player;
import graphe.Sommet;

/**
 * Pansement : le petit soin, courant. Rend quelques PV immédiatement.
 */
public class Pansement extends ObjetSoin {
    private static final int SOIN = 2;

    /**
     * @param case_ la case de la carte où le pansement est posé
     */
    public Pansement(Sommet case_) {
        super("Pansement", "/res/soin/pansement.png", case_);
    }

    /**
     * Rend SOIN PV immédiatement
     * @param player le joueur
     */
    @Override
    public void appliquer(Player player) {
        player.soigner(SOIN);
    }
}
