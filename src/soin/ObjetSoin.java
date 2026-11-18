package soin;

import asset.AssetManager;
import entity.Player;
import graphe.Sommet;
import objet.ObjetAuSol;

/**
 * Classe abstraite des objets de soin posés au sol : le joueur les ramasse en marchant sur leur case.
 * Chaque objet fille définit l'effet appliqué au joueur.
 */
public abstract class ObjetSoin extends ObjetAuSol {
    private final String nom;

    /**
     * @param nom le nom de l'objet
     * @param cheminImage le chemin du sprite dans les ressources (ex. "/res/soin/...")
     * @param case_ la case de la carte où l'objet est posé
     */
    protected ObjetSoin(String nom, String cheminImage, Sommet case_) {
        super(AssetManager.getImage(cheminImage, TAILLE, TAILLE), case_);
        this.nom = nom;
    }

    /**
     * Getter du nom de l'objet
     * @return le nom
     */
    public String getNom() {
        return nom;
    }

    /**
     * Indique si le joueur peut ramasser l'objet : inutile de gaspiller un soin quand il a tous ses PV
     * @param player le joueur
     * @return true si le joueur est vivant et blessé
     */
    @Override
    public boolean peutEtreRamassePar(Player player) {
        return !player.estMort() && player.getPv() < player.getPvMax();
    }
}
