package world;

import asset.AssetManager;
import graphe.Coordonnees;
import graphe.Sommet;
import main.GamePanel;
import ui.PolicePixel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Coffre posé sur une ou plusieurs cases de la carte : il bloque le passage et s'ouvre ou se ferme
 * quand le joueur maintient la touche d'interaction à côté de lui
 */
public class Coffre {
    private static final Color CONTOUR = new Color(0x1a, 0x0f, 0x0f);
    private static final Color FOND_JAUGE = new Color(0x3d, 0x2a, 0x12);
    private static final Color JAUGE = new Color(0xf5, 0xd0, 0x8a);

    private final TypeCoffre type;
    // Cases occupées, de gauche à droite
    private final List<Sommet> cases;
    private boolean ouvert;
    // Un coffre ne donne son contenu qu'à la première ouverture
    private boolean fouille;

    /**
     * @param type l'espèce du coffre
     * @param cases les cases qu'il occupe, de gauche à droite (autant que type.getLargeurCases())
     */
    public Coffre(TypeCoffre type, List<Sommet> cases) {
        this.type = type;
        this.cases = List.copyOf(cases);
    }

    /**
     * Ouvre le coffre s'il est fermé, le ferme s'il est ouvert
     */
    public void basculer() {
        this.ouvert = !this.ouvert;
    }

    /**
     * Indique si le coffre est ouvert
     * @return true si ouvert
     */
    public boolean isOuvert() {
        return ouvert;
    }

    /**
     * Fouille le coffre ouvert : seule la première fouille trouve quelque chose
     * @return true si le coffre est ouvert et n'avait encore jamais été fouillé
     */
    public boolean fouiller() {
        if (!ouvert || fouille) {
            return false;
        }
        fouille = true;
        return true;
    }

    /**
     * Getter des cases occupées par le coffre
     * @return la liste non modifiable des cases, de gauche à droite
     */
    public List<Sommet> getCases() {
        return cases;
    }

    /**
     * Abscisse monde du coin haut-gauche de la case la plus à gauche
     * @return x en pixels
     */
    public int getX() {
        return cases.getFirst().getCoordonnees().colonne() * GamePanel.TILE_SIZE;
    }

    /**
     * Ordonnée monde du coin haut-gauche des cases
     * @return y en pixels
     */
    public int getY() {
        return cases.getFirst().getCoordonnees().ligne() * GamePanel.TILE_SIZE;
    }

    /**
     * Largeur du sprite à l'écran : autant de tuiles que de cases occupées
     * @return la largeur en pixels
     */
    public int getLargeur() {
        return cases.size() * GamePanel.TILE_SIZE;
    }

    /**
     * Hauteur du sprite à l'écran, proportionnelle à sa largeur
     * (le coffre rouge dépasse sur la case du dessus)
     * @return la hauteur en pixels
     */
    public int getHauteur() {
        BufferedImage source = AssetManager.getImage(type.sprite(ouvert));
        return getLargeur() * source.getHeight() / source.getWidth();
    }

    /**
     * Ordonnée monde du haut du sprite, posé sur le bas de ses cases
     * @return y en pixels
     */
    public int getHaut() {
        return getY() + GamePanel.TILE_SIZE - getHauteur();
    }

    /**
     * Dessine le coffre en coordonnées monde, posé sur le bas de ses cases
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        BufferedImage image = AssetManager.getImage(type.sprite(ouvert), getLargeur(), getHauteur());
        g2.drawImage(image, getX(), getHaut(), null);
    }

    /**
     * Dessine, au-dessus du coffre, la touche "E" à maintenir ou la jauge de maintien en cours
     * @param g2 le contexte graphique 2D, en coordonnées monde
     * @param progression avancement du maintien, de 0 (pas commencé) à 1 (terminé)
     */
    public void renderInteraction(Graphics2D g2, double progression) {
        int p = GamePanel.SCALE;
        int centreX = getX() + getLargeur() / 2;
        int haut = getHaut();
        if (progression <= 0) {
            int taille = 2 * p;
            String touche = "E";
            int x = centreX - PolicePixel.largeur(touche, taille) / 2;
            int y = haut - PolicePixel.hauteur(taille) - 2 * p;
            PolicePixel.dessiner(g2, touche, x, y, taille);
            return;
        }
        int largeur = 24 * p;
        int hauteur = 4 * p;
        int x = centreX - largeur / 2;
        int y = haut - hauteur - 2 * p;
        g2.setColor(CONTOUR);
        g2.fillRect(x, y, largeur, hauteur);
        g2.setColor(FOND_JAUGE);
        g2.fillRect(x + p, y + p, largeur - 2 * p, hauteur - 2 * p);
        // Remplissage arrondi à un pixel d'art pour rester sur la grille
        int rempli = (int) ((largeur - 2 * p) * Math.min(1, progression)) / p * p;
        g2.setColor(JAUGE);
        g2.fillRect(x + p, y + p, rempli, hauteur - 2 * p);
    }

    /**
     * Indique si une case est juste à côté du coffre (une des 8 voisines de l'une de ses cases)
     * @param case_ la case à tester (null accepté)
     * @return true si la case touche le coffre, sans en faire partie
     */
    public boolean estAdjacent(Sommet case_) {
        if (case_ == null || cases.contains(case_)) {
            return false;
        }
        Coordonnees a = case_.getCoordonnees();
        for (Sommet sommet : cases) {
            Coordonnees b = sommet.getCoordonnees();
            if (Math.abs(a.ligne() - b.ligne()) <= 1 && Math.abs(a.colonne() - b.colonne()) <= 1) {
                return true;
            }
        }
        return false;
    }
}
