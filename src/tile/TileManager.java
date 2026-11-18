package tile;

import asset.AssetManager;
import main.GamePanel;
import world.World;

import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Gestionnaire des tuiles et de la carte du monde
 */
public class TileManager {
    private World world;
    private Tile[] tiles;
    private int[][] mapTileNum = new int[0][0];

    public TileManager(World world) {
        this.world = world;
        this.tiles = new Tile[16];

        this.getTilesImages();
        this.loadMap("/res/map/bl2.txt");
    }

    /**
     * Méthode qui attribue les images et les collisions à chaque type de tuile
     */
    public void getTilesImages() {
        tiles[0] = new Tile();
        tiles[0].setImage(AssetManager.getImage("/res/tiles/deserticGround.png"));

        tiles[1] = new Tile();
        tiles[1].setImage(AssetManager.getImage("/res/tiles/deserticWall.png"));
        tiles[1].setCollision(true);

        tiles[2] = new Tile();
        tiles[2].setImage(AssetManager.getImage("/res/tiles/slag.png"));
        tiles[2].setCollision(true);

        tiles[3] = new Tile();
        tiles[3].setImage(AssetManager.getImage("/res/tiles/hyperionWall.png"));
        tiles[3].setCollision(true);

        tiles[4] = new Tile();
        tiles[4].setImage(AssetManager.getImage("/res/tiles/hyperionGround.png"));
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
     * Dessine toutes les tuiles de la carte
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        for (int row = 0; row < mapTileNum.length; row++) {
            for (int col = 0; col < mapTileNum[row].length; col++) {
                int tileNum = mapTileNum[row][col];
                int x = col * GamePanel.TILE_SIZE;
                int y = row * GamePanel.TILE_SIZE;

                if (tiles[tileNum] != null && tiles[tileNum].getImage() != null) {
                    g2.drawImage(tiles[tileNum].getImage(), x, y, GamePanel.TILE_SIZE, GamePanel.TILE_SIZE, null);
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