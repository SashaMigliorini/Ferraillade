package entity;

import asset.AssetManager;
import main.GamePanel;

import java.awt.image.BufferedImage;

/**
 * Animation de marche à deux images par direction, partagée par le joueur et les monstres.
 * Les sprites sont chargés une seule fois, déjà mis à l'échelle d'une tuile.
 */
public class AnimationMarche {
    // Nombre d'images de jeu entre deux changements de pas
    private static final int IMAGES_PAR_PAS = 12;

    // Indexé par [direction.ordinal()][pas]
    private final BufferedImage[][] images = new BufferedImage[Direction.values().length][2];
    private int compteur = 0;
    private int pas = 0;

    /**
     * Charge les 8 sprites d'un dossier de ressources, nommés "nom_direction_1.png" et "nom_direction_2.png",
     * à la taille d'une tuile
     * @param nom le nom du dossier dans /res/, identique au préfixe des fichiers (ex. "ferrailleur")
     */
    public AnimationMarche(String nom) {
        this(nom, GamePanel.TILE_SIZE);
    }

    /**
     * Charge les 8 sprites d'un dossier de ressources, mis à l'échelle d'un carré de la taille donnée
     * @param nom le nom du dossier dans /res/, identique au préfixe des fichiers (ex. "araignee")
     * @param taille le côté du sprite à l'écran, en pixels
     */
    public AnimationMarche(String nom, int taille) {
        for (Direction direction : Direction.values()) {
            for (int i = 0; i < 2; i++) {
                String chemin = "/res/" + nom + "/" + nom + "_" + direction.getSuffixe() + "_" + (i + 1) + ".png";
                images[direction.ordinal()][i] = AssetManager.getImage(chemin, taille, taille);
            }
        }
    }

    /**
     * Fait avancer l'animation d'une image de jeu, à appeler seulement quand l'entité marche
     */
    public void avancer() {
        compteur++;
        if (compteur > IMAGES_PAR_PAS) {
            pas = 1 - pas;
            compteur = 0;
        }
    }

    /**
     * Renvoie le sprite courant pour une direction
     * @param direction la direction de l'entité
     * @return l'image à dessiner, à la taille d'une tuile
     */
    public BufferedImage image(Direction direction) {
        return images[direction.ordinal()][pas];
    }
}
