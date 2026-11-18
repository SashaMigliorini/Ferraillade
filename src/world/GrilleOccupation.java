package world;

import entity.Entity;
import graphe.Coordonnees;
import graphe.Sommet;

/**
 * Réservation des cases de la carte : une case ne peut être occupée (ou visée) que par une entité à la fois.
 * Empêche les monstres de s'empiler sur la même case et les pousse à encercler le joueur.
 */
public class GrilleOccupation {
    // Indexé par [ligne][colonne], null si la case est libre
    private final Entity[][] occupants;

    /**
     * @param nbLignes le nombre de lignes de la carte
     * @param nbColonnes le nombre de colonnes de la carte
     */
    public GrilleOccupation(int nbLignes, int nbColonnes) {
        this.occupants = new Entity[nbLignes][nbColonnes];
    }

    /**
     * Indique si une entité peut prendre une case
     * @param sommet la case
     * @param demandeur l'entité qui veut la prendre
     * @return true si la case est libre ou déjà tenue par le demandeur
     */
    public boolean estLibre(Sommet sommet, Entity demandeur) {
        Coordonnees c = sommet.getCoordonnees();
        Entity occupant = occupants[c.ligne()][c.colonne()];
        return occupant == null || occupant == demandeur;
    }

    /**
     * Réserve une case pour une entité
     * @param sommet la case
     * @param entity l'entité qui la prend
     */
    public void occuper(Sommet sommet, Entity entity) {
        Coordonnees c = sommet.getCoordonnees();
        occupants[c.ligne()][c.colonne()] = entity;
    }

    /**
     * Libère une case, seulement si elle est tenue par cette entité
     * @param sommet la case (ignorée si null)
     * @param entity l'entité qui la quitte
     */
    public void liberer(Sommet sommet, Entity entity) {
        if (sommet == null) {
            return;
        }
        Coordonnees c = sommet.getCoordonnees();
        if (occupants[c.ligne()][c.colonne()] == entity) {
            occupants[c.ligne()][c.colonne()] = null;
        }
    }
}
