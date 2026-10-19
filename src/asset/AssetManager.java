package asset;

import javax.imageio.ImageIO;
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