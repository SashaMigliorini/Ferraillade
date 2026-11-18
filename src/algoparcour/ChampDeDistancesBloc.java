package algoparcour;

import graphe.Graphe;
import graphe.Sommet;

import java.util.Arrays;

/**
 * Champ de distances pour une entité qui occupe un bloc carré de plusieurs cases (ex. un boss de 2x2).
 * Une position est repérée par la case haut-gauche du bloc (son « ancre ») et n'est valable que si
 * toutes les cases du bloc sont traversables : le bloc ne s'engage donc jamais dans un couloir trop étroit.
 * Les sources sont les ancres dont le bloc contient la case cible ou la touche par un côté (pas seulement par un coin).
 */
public class ChampDeDistancesBloc {
    public static final int INACCESSIBLE = ChampDeDistances.INACCESSIBLE;
    // Déplacements d'une ancre : haut, bas, gauche, droite
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final int taille;
    private final int nbLignes;
    private final int nbColonnes;
    // Indexés par [ligne][colonne] de l'ancre
    private final boolean[][] posable;
    private final int[][] distances;
    // File du parcours en largeur (ancres encodées ligne * nbColonnes + colonne), réutilisée d'un calcul à l'autre
    private final int[] file;
    private Sommet source;

    /**
     * Les positions valables sont calculées une fois : le graphe doit déjà contenir ses obstacles (coffres)
     * @param graphe le graphe de la carte
     * @param taille le côté du bloc, en cases
     */
    public ChampDeDistancesBloc(Graphe graphe, int taille) {
        this.taille = taille;
        this.nbLignes = graphe.getNbLignes();
        this.nbColonnes = graphe.getNbColonnes();
        this.posable = new boolean[nbLignes][nbColonnes];
        this.distances = new int[nbLignes][nbColonnes];
        this.file = new int[Math.max(1, nbLignes * nbColonnes)];
        for (int ligne = 0; ligne < nbLignes; ligne++) {
            for (int colonne = 0; colonne < nbColonnes; colonne++) {
                posable[ligne][colonne] = blocTraversable(graphe, ligne, colonne);
            }
            Arrays.fill(distances[ligne], INACCESSIBLE);
        }
    }

    /**
     * Indique si toutes les cases du bloc ancré en (ligne, colonne) existent et sont traversables
     */
    private boolean blocTraversable(Graphe graphe, int ligne, int colonne) {
        for (int dl = 0; dl < taille; dl++) {
            for (int dc = 0; dc < taille; dc++) {
                Sommet sommet = graphe.GetSommet(ligne + dl, colonne + dc);
                if (sommet == null || !graphe.estTraversable(sommet)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Recalcule les distances vers une nouvelle case cible ; ne fait rien si elle n'a pas changé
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
        int sl = source.getCoordonnees().ligne();
        int sc = source.getCoordonnees().colonne();
        int debut = 0;
        int fin = 0;
        // Le bloc ancré en (l, c) couvre les lignes l..l+taille-1 et touche la source si l-1 <= sl <= l+taille
        // (idem en colonnes) ; un simple contact par un coin est exclu, trop loin pour mordre
        for (int l = sl - taille; l <= sl + 1; l++) {
            for (int c = sc - taille; c <= sc + 1; c++) {
                boolean ligneDansBloc = sl >= l && sl < l + taille;
                boolean colonneDansBloc = sc >= c && sc < c + taille;
                if ((ligneDansBloc || colonneDansBloc) && estPosable(l, c)) {
                    distances[l][c] = 0;
                    file[fin++] = l * nbColonnes + c;
                }
            }
        }
        while (debut < fin) {
            int code = file[debut++];
            int l = code / nbColonnes;
            int c = code % nbColonnes;
            int suivante = distances[l][c] + 1;
            for (int[] d : DIRECTIONS) {
                int vl = l + d[0];
                int vc = c + d[1];
                if (estPosable(vl, vc) && distances[vl][vc] == INACCESSIBLE) {
                    distances[vl][vc] = suivante;
                    file[fin++] = vl * nbColonnes + vc;
                }
            }
        }
    }

    /**
     * Indique si un bloc peut être ancré en (ligne, colonne)
     * @param ligne la ligne de l'ancre
     * @param colonne la colonne de l'ancre
     * @return false hors de la carte ou si une case du bloc est un obstacle
     */
    public boolean estPosable(int ligne, int colonne) {
        return ligne >= 0 && colonne >= 0 && ligne < nbLignes && colonne < nbColonnes && posable[ligne][colonne];
    }

    /**
     * Distance en déplacements d'une case entre le bloc ancré en (ligne, colonne) et la case cible
     * @param ligne la ligne de l'ancre
     * @param colonne la colonne de l'ancre
     * @return le nombre de pas (0 si le bloc touche déjà la cible), ou INACCESSIBLE
     */
    public int distance(int ligne, int colonne) {
        if (!estPosable(ligne, colonne)) {
            return INACCESSIBLE;
        }
        return distances[ligne][colonne];
    }

    /**
     * Getter du côté du bloc
     * @return la taille du bloc en cases
     */
    public int getTaille() {
        return taille;
    }
}
