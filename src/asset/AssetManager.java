package asset;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Gestionnaire et cache des ressources visuelles du jeu
 */
public class AssetManager {
    private static final Map<String, BufferedImage> images = new HashMap<>();
    // Images déjà mises à l'échelle (et éventuellement retournées), au format de l'écran
    private static final Map<String, BufferedImage> imagesPretes = new HashMap<>();

    /**
     * Récupère une image depuis le cache ou la charge si elle n'est pas encore en mémoire
     * @param path le chemin absolu de la ressource dans le classpath
     * @return la BufferedImage correspondante
     */
    public static BufferedImage getImage(String path) {
        if (!images.containsKey(path)) {
            images.put(path, load(path));
        }
        return images.get(path);
    }

    /**
     * Récupère une image déjà mise à l'échelle, au format de pixels de l'écran.
     * La dessiner à sa taille réelle évite tout redimensionnement pendant le rendu
     * et lui permet d'être accélérée par la carte graphique.
     * @param path le chemin absolu de la ressource dans le classpath
     * @param largeur la largeur voulue en pixels
     * @param hauteur la hauteur voulue en pixels
     * @return l'image mise à l'échelle, partagée via le cache
     */
    public static BufferedImage getImage(String path, int largeur, int hauteur) {
        return imagesPretes.computeIfAbsent(path + "@" + largeur + "x" + hauteur,
                cle -> preparer(getImage(path), largeur, hauteur, false));
    }

    /**
     * Comme getImage(path, largeur, hauteur), mais retournée horizontalement (effet miroir)
     * @param path le chemin absolu de la ressource dans le classpath
     * @param largeur la largeur voulue en pixels
     * @param hauteur la hauteur voulue en pixels
     * @return l'image mise à l'échelle et retournée, partagée via le cache
     */
    public static BufferedImage getImageMiroir(String path, int largeur, int hauteur) {
        return imagesPretes.computeIfAbsent("miroir:" + path + "@" + largeur + "x" + hauteur,
                cle -> preparer(getImage(path), largeur, hauteur, true));
    }

    /**
     * Copie une image dans une image compatible avec l'écran, à la taille voulue,
     * en plus proche voisin pour garder des pixels nets
     * @param source l'image d'origine
     * @param largeur la largeur voulue
     * @param hauteur la hauteur voulue
     * @param miroir true pour retourner l'image horizontalement
     * @return la nouvelle image
     */
    private static BufferedImage preparer(BufferedImage source, int largeur, int hauteur, boolean miroir) {
        BufferedImage cible = creerImageCompatible(largeur, hauteur, source.getTransparency());
        Graphics2D g2 = cible.createGraphics();
        g2.setComposite(AlphaComposite.Src);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (miroir) {
            // Largeur négative : drawImage retourne l'image en miroir
            g2.drawImage(source, largeur, 0, -largeur, hauteur, null);
        } else {
            g2.drawImage(source, 0, 0, largeur, hauteur, null);
        }
        g2.dispose();
        return cible;
    }

    /**
     * Crée une image vide au format de pixels de l'écran (ARGB si aucun écran n'est disponible)
     * @param largeur la largeur en pixels
     * @param hauteur la hauteur en pixels
     * @param transparence Transparency.OPAQUE, BITMASK ou TRANSLUCENT
     * @return l'image vide
     */
    private static BufferedImage creerImageCompatible(int largeur, int hauteur, int transparence) {
        if (GraphicsEnvironment.isHeadless()) {
            return new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_ARGB);
        }
        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration();
        return gc.createCompatibleImage(largeur, hauteur, transparence);
    }

    /**
     * Charge une image depuis le flux de ressources
     * @param path chemin vers le fichier
     * @return l'image chargée
     */
    private static BufferedImage load(String path) {
        try (InputStream is = AssetManager.class.getResourceAsStream(path)) {
            Objects.requireNonNull(is, "Ressource introuvable : " + path);
            return ImageIO.read(is);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors du chargement de l'image : " + path, e);
        }
    }
}
