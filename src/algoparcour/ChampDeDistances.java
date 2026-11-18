package algoparcour;

import graphe.Coordonnees;
import graphe.Graphe;
import graphe.Sommet;

import java.util.Arrays;

/**
 * Champ de distances (« flow field ») : nombre de cases à parcourir depuis chaque case de la carte
 * jusqu'à une case source, calculé par un parcours en largeur (BFS).
 * Un seul calcul sert à tous les monstres : chacun n'a plus qu'à descendre vers le voisin le plus proche
 * de la source, quel que soit leur nombre. Le calcul n'est refait que lorsque la source change de case.
 */
public class ChampDeDistances {
    public static final int INACCESSIBLE = Integer.MAX_VALUE;

    private final Graphe graphe;
    // Indexé par [ligne][colonne]
    private final int[][] distances;
    // File du parcours en largeur, réutilisée d'un calcul à l'autre (chaque case y entre au plus une fois)
    private final Sommet[] file;
    private Sommet source;

    /**
     * @param graphe le graphe de la carte
     */
    public ChampDeDistances(Graphe graphe) {
        this.graphe = graphe;
        this.distances = new int[graphe.getNbLignes()][graphe.getNbColonnes()];
        this.file = new Sommet[Math.max(1, graphe.getNbLignes() * graphe.getNbColonnes())];
        for (int[] ligne : distances) {
            Arrays.fill(ligne, INACCESSIBLE);
        }
    }

    /**
     * Recalcule les distances vers une nouvelle source ; ne fait rien si la source n'a pas changé
     * @param nouvelleSource la case à atteindre (ignorée si null)
     */
    public void calculer(Sommet nouvelleSource) {
        if (nouvelleSource == null || nouvelleSource == source) {
            return;
        }
        source = nouvelleSource;
        for (int[] ligne : distances) {
            Arrays.fill(ligne, INACCESSIBLE);
        }
        int debut = 0;
        int fin = 0;
        file[fin++] = source;
        definir(source, 0);
        while (debut < fin) {
            Sommet courant = file[debut++];
            int suivante = distance(courant) + 1;
            for (Sommet voisin : courant.getVoisins()) {
                if (distance(voisin) == INACCESSIBLE) {
                    definir(voisin, suivante);
                    file[fin++] = voisin;
                }
            }
        }
    }

    /**
     * Distance en cases entre un sommet et la source
     * @param sommet le sommet (null accepté)
     * @return le nombre de cases, ou INACCESSIBLE si aucun chemin n'existe
     */
    public int distance(Sommet sommet) {
        if (sommet == null) {
            return INACCESSIBLE;
        }
        Coordonnees c = sommet.getCoordonnees();
        return distances[c.ligne()][c.colonne()];
    }

    /**
     * Getter de la case source actuelle
     * @return le sommet vers lequel les distances sont calculées, null avant le premier calcul
     */
    public Sommet getSource() {
        return source;
    }

    /**
     * Enregistre la distance d'un sommet
     * @param sommet le sommet
     * @param distance sa distance à la source
     */
    private void definir(Sommet sommet, int distance) {
        Coordonnees c = sommet.getCoordonnees();
        distances[c.ligne()][c.colonne()] = distance;
    }
}
