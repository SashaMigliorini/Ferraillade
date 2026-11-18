package soin;

import entity.Player;
import graphe.Sommet;

/**
 * Seringue : le gros soin, rare. Rend d'un coup une bonne partie des PV.
 */
public class Seringue extends ObjetSoin {
    private static final int SOIN = 6;

    /**
     * @param case_ la case de la carte où la seringue est posée
     */
    public Seringue(Sommet case_) {
        super("Seringue", "/res/soin/seringue.png", case_);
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
