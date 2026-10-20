package graphe;

import tile.Tile;

import java.util.ArrayList;

/**
 * Sommet du graphe : une case de la carte et la liste de ses cases voisines
 */
public class Sommet {
    private Tile typeTile;
    private ArrayList<Sommet> voisins;
    private final Coordonnees coordonnees;

    /**
     * Getter du type de tuile de la case
     * @return une Tile
     */
    public Tile getTypeTile() {
        return typeTile;
    }

    /**
     * Getter des sommets voisins
     * @return la liste des sommets voisins traversables
     */
    public ArrayList<Sommet> getVoisins() {
        return voisins;
    }

    /**
     * Getter de la position du sommet sur la carte
     * @return les Coordonnees de la case
     */
    public Coordonnees getCoordonnees() {
        return coordonnees;
    }

    public Sommet(Tile typeTile, Coordonnees coordonnees){
        this.typeTile = typeTile;
        this.coordonnees = coordonnees;
        voisins = new ArrayList<Sommet>();
    }

    /**
     * Ajoute un sommet à la liste des voisins
     * @param sommet le sommet voisin à ajouter
     */
    public void AjouterVoisins(Sommet sommet) {
        voisins.add(sommet);
    }
}
