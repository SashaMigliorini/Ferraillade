package world;

import algoparcour.ChampDeDistances;
import asset.AssetManager;
import graphe.Graphe;
import graphe.Sommet;
import main.GamePanel;
import math.Vector2D;
import tile.TileManager;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Set;

/**
 * Porte bleutée de 2 cases encastrée dans un muret : elle reste solide comme le mur,
 * et le joueur qui la touche part vers la carte qui lui est associée.
 * Elle s'ouvre toujours vers l'intérieur de la carte, devant 2 cases de sol accessibles.
 */
public class Porte {
    // Numéros des tuiles de muret pouvant accueillir une porte (mur désertique, mur de station, brique)
    private static final Set<Integer> MURETS = Set.of(1, 3, 5);

    /**
     * Côté de la carte vers lequel la porte est cherchée, et donc mur dans lequel elle est encastrée
     */
    public enum Cote {
        // ligne2/colonne2 : décalage de la 2e case de la porte ; devantL/devantC : décalage de la case devant
        HAUT(0, 1, 1, 0, "/res/porte/porte_horizontale.png"),
        BAS(0, 1, -1, 0, "/res/porte/porte_horizontale.png"),
        GAUCHE(1, 0, 0, 1, "/res/porte/porte_verticale.png"),
        DROITE(1, 0, 0, -1, "/res/porte/porte_verticale.png");

        private final int ligne2;
        private final int colonne2;
        private final int devantL;
        private final int devantC;
        private final String sprite;

        Cote(int ligne2, int colonne2, int devantL, int devantC, String sprite) {
            this.ligne2 = ligne2;
            this.colonne2 = colonne2;
            this.devantL = devantL;
            this.devantC = devantC;
            this.sprite = sprite;
        }

        /**
         * Indique si la porte est horizontale (dans un mur du haut ou du bas)
         * @return true pour HAUT et BAS
         */
        boolean estHorizontale() {
            return colonne2 == 1;
        }

        /**
         * Éloignement d'une case par rapport au bord de la carte de ce côté (plus petit = plus près)
         * @param ligne la ligne de la case
         * @param colonne la colonne de la case
         * @param nbLignes le nombre de lignes de la carte
         * @param nbColonnes le nombre de colonnes de la carte
         * @return le nombre de cases jusqu'au bord
         */
        int eloignementDuBord(int ligne, int colonne, int nbLignes, int nbColonnes) {
            return switch (this) {
                case HAUT -> ligne;
                case BAS -> nbLignes - 1 - ligne;
                case GAUCHE -> colonne;
                case DROITE -> nbColonnes - 1 - colonne;
            };
        }
    }

    private final Cote cote;
    // Coin haut-gauche de la porte (sa 1re case), en [ligne][colonne]
    private final int ligne;
    private final int colonne;
    // Indice de la carte chargée quand le joueur touche la porte
    private final int carteCible;
    // Les 2 cases de sol juste devant la porte
    private final List<Sommet> devant;

    private Porte(Cote cote, int ligne, int colonne, int carteCible, List<Sommet> devant) {
        this.cote = cote;
        this.ligne = ligne;
        this.colonne = colonne;
        this.carteCible = carteCible;
        this.devant = devant;
    }

    /**
     * Cherche l'emplacement de la porte : 2 cases de muret côte à côte (dans l'axe du côté demandé),
     * avec devant elles 2 cases traversables accessibles depuis le point d'apparition.
     * On garde l'emplacement le plus proche du bord de la carte de ce côté, puis le plus proche du milieu
     * de ce bord. Le résultat ne dépend que de la carte : on retrouve toujours la même porte au retour.
     * @param tileManager la carte
     * @param graphe le graphe de la carte, avant la pose des coffres
     * @param champ les distances depuis le point d'apparition
     * @param cote le côté de la carte où placer la porte
     * @param carteCible l'indice de la carte vers laquelle mène la porte
     * @return la porte, ou null si aucun muret ne convient
     */
    public static Porte trouver(TileManager tileManager, Graphe graphe, ChampDeDistances champ, Cote cote, int carteCible) {
        int[][] map = tileManager.getMapTileNum();
        int nbLignes = graphe.getNbLignes();
        int nbColonnes = graphe.getNbColonnes();
        Porte meilleure = null;
        int meilleurBord = Integer.MAX_VALUE;
        int meilleurMilieu = Integer.MAX_VALUE;
        for (int l = 0; l < nbLignes - cote.ligne2; l++) {
            for (int c = 0; c < nbColonnes - cote.colonne2; c++) {
                int l2 = l + cote.ligne2;
                int c2 = c + cote.colonne2;
                if (!MURETS.contains(map[l][c]) || !MURETS.contains(map[l2][c2])) {
                    continue;
                }
                Sommet devant1 = graphe.GetSommet(l + cote.devantL, c + cote.devantC);
                Sommet devant2 = graphe.GetSommet(l2 + cote.devantL, c2 + cote.devantC);
                if (champ.distance(devant1) == ChampDeDistances.INACCESSIBLE
                        || champ.distance(devant2) == ChampDeDistances.INACCESSIBLE) {
                    continue;
                }
                int bord = cote.eloignementDuBord(l, c, nbLignes, nbColonnes);
                // Écart au milieu du bord, en demi-cases (la porte est centrée entre ses 2 cases)
                int milieu = cote.estHorizontale()
                        ? Math.abs(2 * c + 1 - nbColonnes)
                        : Math.abs(2 * l + 1 - nbLignes);
                if (bord < meilleurBord || (bord == meilleurBord && milieu < meilleurMilieu)) {
                    meilleurBord = bord;
                    meilleurMilieu = milieu;
                    meilleure = new Porte(cote, l, c, carteCible, List.of(devant1, devant2));
                }
            }
        }
        return meilleure;
    }

    /**
     * Getter de la carte vers laquelle mène la porte
     * @return l'indice de la carte cible
     */
    public int getCarteCible() {
        return carteCible;
    }

    /**
     * Getter des cases de sol devant la porte (à garder libres de tout coffre)
     * @return les 2 sommets devant la porte
     */
    public List<Sommet> getDevant() {
        return devant;
    }

    /**
     * Rectangle occupé par la porte, en coordonnées monde
     * @return un nouveau Rectangle en pixels
     */
    public Rectangle getZone() {
        int taille = GamePanel.TILE_SIZE;
        return new Rectangle(colonne * taille, ligne * taille,
                (1 + cote.colonne2) * taille, (1 + cote.ligne2) * taille);
    }

    /**
     * Position où placer le joueur qui arrive par cette porte : juste devant elle, centré sur ses 2 cases
     * @return un nouveau Vector2D en coordonnées monde (coin haut-gauche du sprite du joueur)
     */
    public Vector2D getPositionArrivee() {
        int taille = GamePanel.TILE_SIZE;
        Sommet premiere = devant.getFirst();
        double x = premiere.getCoordonnees().colonne() * taille + cote.colonne2 * taille / 2.0;
        double y = premiere.getCoordonnees().ligne() * taille + cote.ligne2 * taille / 2.0;
        return new Vector2D(x, y);
    }

    /**
     * Dessine la porte par-dessus le muret, en coordonnées monde
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        Rectangle zone = getZone();
        BufferedImage image = AssetManager.getImage(cote.sprite, zone.width, zone.height);
        g2.drawImage(image, zone.x, zone.y, null);
    }
}
