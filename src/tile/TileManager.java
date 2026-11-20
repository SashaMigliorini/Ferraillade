package tile;

import asset.AssetManager;
import main.GamePanel;
import world.Camera;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Gestionnaire des tuiles et de la carte du monde
 */
public class TileManager {
    private Tile[] tiles;
    private int[][] mapTileNum = new int[0][0];

    /**
     * @param cheminCarte le chemin de la carte à charger dans les ressources (ex. "/res/map/depart.txt")
     */
    public TileManager(String cheminCarte) {
        this.tiles = new Tile[16];

        this.getTilesImages();
        this.loadMap(cheminCarte);
    }

    /**
     * Méthode qui attribue les images et les collisions à chaque type de tuile
     */
    public void getTilesImages() {
        tiles[0] = new Tile();
        tiles[0].setImage(tuile("/res/tiles/deserticGround.png"));

        tiles[1] = new Tile();
        tiles[1].setImage(tuile("/res/tiles/deserticWall.png"));
        tiles[1].setCollision(true);

        tiles[2] = new Tile();
        tiles[2].setImage(tuile("/res/tiles/slag.png"));
        tiles[2].setCollision(true);

        tiles[3] = new Tile();
        tiles[3].setImage(tuile("/res/tiles/stationWall.png"));
        tiles[3].setCollision(true);

        tiles[4] = new Tile();
        tiles[4].setImage(tuile("/res/tiles/stationGround.png"));

        tiles[5] = new Tile();
        tiles[5].setImage(tuile("/res/tiles/brick.png"));
        tiles[5].setCollision(true);

        tiles[6] = new Tile();
        tiles[6].setImage(tuile("/res/tiles/water.png"));
        tiles[6].setCollision(true);
    }

    /**
     * Charge l'image d'une tuile, mise à l'échelle une fois pour toutes à TILE_SIZE
     * @param chemin le chemin de l'image dans les ressources
     * @return l'image prête à être dessinée sans redimensionnement
     */
    private static BufferedImage tuile(String chemin) {
        return AssetManager.getImage(chemin, GamePanel.TILE_SIZE, GamePanel.TILE_SIZE);
    }

    /**
     * Charge la carte depuis un fichier texte de numéros de tuiles séparés par des espaces
     * @param filePath le chemin absolu de la ressource dans le classpath
     */
    public void loadMap(String filePath) {
        InputStream fileStream = getClass().getResourceAsStream(filePath);
        if (fileStream == null) {
            System.err.println("Fichier de carte introuvable : " + filePath);
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(fileStream, StandardCharsets.UTF_8))) {
            List<String> lines = reader.lines().filter(line -> !line.isBlank()).toList();
            // La largeur de la carte est celle de la 1re ligne : les valeurs en trop sur les lignes suivantes sont ignorées
            int maxCol = lines.get(0).trim().split("\\s+").length;
            mapTileNum = new int[lines.size()][maxCol];
            for (int row = 0; row < lines.size(); row++) {
                String[] values = lines.get(row).trim().split("\\s+");
                for (int col = 0; col < maxCol; col++) {
                    mapTileNum[row][col] = Integer.parseInt(values[col]);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Dessine uniquement les tuiles visibles par la caméra (environ 17 x 13 au lieu de toute la carte)
     * @param g2 le contexte graphique 2D, déjà translaté par la caméra
     * @param camera la caméra, pour savoir quelles cases sont à l'écran
     */
    public void render(Graphics2D g2, Camera camera) {
        int taille = GamePanel.TILE_SIZE;
        int ligneDebut = Math.max(0, Math.floorDiv(camera.getY(), taille));
        int ligneFin = Math.min(mapTileNum.length - 1, Math.floorDiv(camera.getY() + GamePanel.SCREEN_HEIGHT - 1, taille));
        for (int row = ligneDebut; row <= ligneFin; row++) {
            int[] ligne = mapTileNum[row];
            int colonneDebut = Math.max(0, Math.floorDiv(camera.getX(), taille));
            int colonneFin = Math.min(ligne.length - 1, Math.floorDiv(camera.getX() + GamePanel.SCREEN_WIDTH - 1, taille));
            for (int col = colonneDebut; col <= colonneFin; col++) {
                Tile tile = tiles[ligne[col]];
                if (tile != null && tile.getImage() != null) {
                    // Image déjà à la taille d'une tuile : copie directe, sans redimensionnement
                    g2.drawImage(tile.getImage(), col * taille, row * taille, null);
                }
            }
        }
    }

    /**
     * Getter des types de tuiles, indexés par leur numéro
     * @return un tableau de Tile
     */
    public Tile[] getTiles() {
        return tiles;
    }

    /**
     * Getter de la carte
     * @return le numéro de tuile de chaque case, indexé par [ligne][colonne]
     */
    public int[][] getMapTileNum() {
        return mapTileNum;
    }
}