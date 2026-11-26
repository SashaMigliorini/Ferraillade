package ui;

import entity.Player;
import main.GamePanel;
import tile.Tile;
import tile.TileManager;
import world.Coffre;
import world.Porte;
import world.World;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * Carte de la zone courante, ouverte avec C : elle met le jeu en pause et montre toute la carte en réduit,
 * avec la position du joueur (clignotante), les portes et les coffres.
 * Chaque tuile est résumée par la couleur moyenne de son image, assombrie pour les tuiles solides.
 */
public class FenetreCarte {
    private static final Color VOILE = new Color(0, 0, 0, 160);
    private static final Color FOND = new Color(0x14, 0x0e, 0x0b);
    private static final Color BORD = new Color(0x5a, 0x48, 0x38);
    private static final Color TITRE = new Color(0xf5, 0xd0, 0x8a);
    private static final Color JOUEUR = new Color(0xff, 0x40, 0x40);
    private static final Color CONTOUR_JOUEUR = Color.WHITE;
    private static final Color PORTE_SUIVANTE = new Color(0x4c, 0xd9, 0x64);
    private static final Color PORTE_PRECEDENTE = new Color(0x4c, 0x9c, 0xff);
    private static final Color COFFRE = new Color(0xf5, 0xc0, 0x2a);
    private static final Color COFFRE_OUVERT = new Color(0x70, 0x66, 0x5c);
    // Les tuiles solides (murs, eau, slag) sont assombries pour se détacher du sol
    private static final float ASSOMBRISSEMENT_SOLIDE = 0.5f;
    // Demi-période du clignotement du joueur, en millisecondes
    private static final long CLIGNOTEMENT_MS = 300;
    // Entrées de la légende, dans l'ordre d'affichage
    private static final String[] LIBELLES = {"VOUS", "PORTE SUIVANTE", "PORTE PRECEDENTE", "COFFRE", "COFFRE OUVERT"};
    private static final Color[] COULEURS = {JOUEUR, PORTE_SUIVANTE, PORTE_PRECEDENTE, COFFRE, COFFRE_OUVERT};

    private static final int P = GamePanel.SCALE;
    private static final int MARGE = 12 * P;
    private static final int TAILLE_TITRE = 5 * P;
    private static final int TAILLE_LEGENDE = 3;
    private static final int CARRE_LEGENDE = PolicePixel.hauteur(TAILLE_LEGENDE);
    private static final int ESPACE_LEGENDE = 10 * P;
    // Hauteur maximale que peut occuper la carte : écran moins le cadre, le titre et la légende
    private static final int HAUTEUR_MAX_CARTE = GamePanel.SCREEN_HEIGHT - 2 * MARGE
            - (MARGE + PolicePixel.hauteur(TAILLE_TITRE) + MARGE + MARGE + CARRE_LEGENDE + MARGE);
    private static final int LARGEUR_MAX_CARTE = GamePanel.SCREEN_WIDTH - 4 * MARGE;

    // Image d'un pixel par case, recalculée seulement quand la carte change (nouveau TileManager)
    private TileManager carteEnCache;
    private BufferedImage apercu;

    /**
     * Dessine un voile sur le jeu figé, puis le cadre avec le nom de la carte, la carte réduite et sa légende.
     * Doit être appelée en coordonnées écran, sans la translation de la caméra.
     * @param g2 le contexte graphique 2D
     * @param world le monde dont on affiche la carte courante
     */
    public void render(Graphics2D g2, World world) {
        TileManager tileManager = world.getTileManager();
        int[][] cases = tileManager.getMapTileNum();
        if (cases.length == 0) {
            return;
        }
        if (tileManager != this.carteEnCache) {
            this.apercu = construireApercu(tileManager);
            this.carteEnCache = tileManager;
        }
        int nbLignes = cases.length;
        int nbColonnes = cases[0].length;
        // Taille entière d'une case : pixels nets, carte aussi grande que possible
        int tailleCase = Math.max(1, Math.min(LARGEUR_MAX_CARTE / nbColonnes, HAUTEUR_MAX_CARTE / nbLignes));
        int largeurCarte = nbColonnes * tailleCase;
        int hauteurCarte = nbLignes * tailleCase;

        String titre = "CARTE : " + world.getNomCarte();
        int largeurLegende = largeurLegende();
        int largeur = Math.max(Math.max(largeurCarte, largeurLegende), PolicePixel.largeur(titre, TAILLE_TITRE)) + 2 * MARGE;
        int hauteur = MARGE + PolicePixel.hauteur(TAILLE_TITRE) + MARGE + hauteurCarte + MARGE + CARRE_LEGENDE + MARGE;
        int x = (GamePanel.SCREEN_WIDTH - largeur) / 2;
        int y = (GamePanel.SCREEN_HEIGHT - hauteur) / 2;

        g2.setColor(VOILE);
        g2.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
        g2.setColor(BORD);
        g2.fillRect(x - P, y - P, largeur + 2 * P, hauteur + 2 * P);
        g2.setColor(FOND);
        g2.fillRect(x, y, largeur, hauteur);

        PolicePixel.dessiner(g2, titre, x + (largeur - PolicePixel.largeur(titre, TAILLE_TITRE)) / 2, y + MARGE,
                TAILLE_TITRE, TITRE);

        int carteX = x + (largeur - largeurCarte) / 2;
        int carteY = y + MARGE + PolicePixel.hauteur(TAILLE_TITRE) + MARGE;
        g2.setColor(BORD);
        g2.fillRect(carteX - P, carteY - P, largeurCarte + 2 * P, hauteurCarte + 2 * P);
        // Agrandissement au plus proche voisin (rendu par défaut) : chaque pixel devient une case nette
        g2.drawImage(this.apercu, carteX, carteY, largeurCarte, hauteurCarte, null);

        dessinerMarqueurs(g2, world, carteX, carteY, tailleCase);
        dessinerLegende(g2, x + (largeur - largeurLegende) / 2, carteY + hauteurCarte + MARGE);
    }

    /**
     * Dessine les coffres, les portes et le joueur par-dessus la carte réduite
     * @param g2 le contexte graphique 2D
     * @param world le monde à représenter
     * @param carteX abscisse écran du coin haut-gauche de la carte
     * @param carteY ordonnée écran du coin haut-gauche de la carte
     * @param tailleCase taille à l'écran d'une case de la carte, en pixels
     */
    private static void dessinerMarqueurs(Graphics2D g2, World world, int carteX, int carteY, int tailleCase) {
        double echelle = (double) tailleCase / GamePanel.TILE_SIZE;
        for (Coffre coffre : world.getCoffres()) {
            int colonne = coffre.getCases().getFirst().getCoordonnees().colonne();
            int ligne = coffre.getCases().getFirst().getCoordonnees().ligne();
            g2.setColor(coffre.isOuvert() ? COFFRE_OUVERT : COFFRE);
            g2.fillRect(carteX + colonne * tailleCase, carteY + ligne * tailleCase,
                    coffre.getCases().size() * tailleCase, tailleCase);
        }
        for (Porte porte : world.getPortes()) {
            Rectangle zone = porte.getZone();
            g2.setColor(porte.getCarteCible() > world.getIndexCarte() ? PORTE_SUIVANTE : PORTE_PRECEDENTE);
            g2.fillRect(carteX + (int) (zone.x * echelle), carteY + (int) (zone.y * echelle),
                    (int) Math.ceil(zone.width * echelle), (int) Math.ceil(zone.height * echelle));
        }
        // Le joueur clignote pour être repéré d'un coup d'œil
        if ((System.currentTimeMillis() / CLIGNOTEMENT_MS) % 2 == 0) {
            Player player = world.getPlayer();
            Rectangle hitbox = player.getHitbox();
            double centreX = player.getPosition().getX() + hitbox.x + hitbox.width / 2.0;
            double centreY = player.getPosition().getY() + hitbox.y + hitbox.height / 2.0;
            int taille = Math.max(tailleCase, 3 * P);
            int px = carteX + (int) (centreX * echelle) - taille / 2;
            int py = carteY + (int) (centreY * echelle) - taille / 2;
            g2.setColor(CONTOUR_JOUEUR);
            g2.fillRect(px - P, py - P, taille + 2 * P, taille + 2 * P);
            g2.setColor(JOUEUR);
            g2.fillRect(px, py, taille, taille);
        }
    }

    /**
     * Largeur totale de la légende : un carré de couleur puis son libellé, pour chaque entrée
     * @return la largeur en pixels
     */
    private static int largeurLegende() {
        int largeur = 0;
        for (String libelle : LIBELLES) {
            largeur += CARRE_LEGENDE + TAILLE_LEGENDE * 2 + PolicePixel.largeur(libelle, TAILLE_LEGENDE);
        }
        return largeur + (LIBELLES.length - 1) * ESPACE_LEGENDE;
    }

    /**
     * Dessine la légende sur une ligne
     * @param g2 le contexte graphique 2D
     * @param x abscisse écran du début de la légende
     * @param y ordonnée écran du haut de la légende
     */
    private static void dessinerLegende(Graphics2D g2, int x, int y) {
        for (int i = 0; i < LIBELLES.length; i++) {
            g2.setColor(COULEURS[i]);
            g2.fillRect(x, y, CARRE_LEGENDE, CARRE_LEGENDE);
            x += CARRE_LEGENDE + TAILLE_LEGENDE * 2;
            PolicePixel.dessiner(g2, LIBELLES[i], x, y, TAILLE_LEGENDE, Color.WHITE);
            x += PolicePixel.largeur(LIBELLES[i], TAILLE_LEGENDE) + ESPACE_LEGENDE;
        }
    }

    /**
     * Construit l'aperçu de la carte : un pixel par case, de la couleur moyenne de sa tuile
     * @param tileManager la carte à résumer
     * @return une image de nbColonnes x nbLignes pixels
     */
    private static BufferedImage construireApercu(TileManager tileManager) {
        int[][] cases = tileManager.getMapTileNum();
        Tile[] tiles = tileManager.getTiles();
        int[] couleurs = new int[tiles.length];
        for (int i = 0; i < tiles.length; i++) {
            couleurs[i] = couleurTuile(tiles[i]);
        }
        BufferedImage image = new BufferedImage(cases[0].length, cases.length, BufferedImage.TYPE_INT_RGB);
        for (int ligne = 0; ligne < cases.length; ligne++) {
            for (int colonne = 0; colonne < cases[ligne].length; colonne++) {
                int numero = cases[ligne][colonne];
                image.setRGB(colonne, ligne, numero >= 0 && numero < couleurs.length ? couleurs[numero] : 0);
            }
        }
        return image;
    }

    /**
     * Couleur moyenne d'une tuile, assombrie si elle est solide
     * @param tile la tuile, éventuellement null
     * @return la couleur en RGB, noire pour une tuile absente ou sans image
     */
    static int couleurTuile(Tile tile) {
        if (tile == null || tile.getImage() == null) {
            return 0;
        }
        BufferedImage image = tile.getImage();
        long rouge = 0, vert = 0, bleu = 0;
        int nb = image.getWidth() * image.getHeight();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);
                rouge += (rgb >> 16) & 0xff;
                vert += (rgb >> 8) & 0xff;
                bleu += rgb & 0xff;
            }
        }
        float facteur = tile.isCollision() ? ASSOMBRISSEMENT_SOLIDE : 1f;
        int r = (int) (rouge / nb * facteur);
        int v = (int) (vert / nb * facteur);
        int b = (int) (bleu / nb * facteur);
        return (r << 16) | (v << 8) | b;
    }
}
