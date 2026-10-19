package tile;

import asset.AssetManager;
import main.GamePanel;
import world.World;

import java.awt.Graphics2D;
import java.io.InputStream;
import java.util.Scanner;

public class TileManager {
    private World world;
    private Tile[] tiles;
    private int[][] mapTileNum;

    public TileManager(World world) {
        this.world = world;
        this.tiles = new Tile[16];
        this.mapTileNum = new int[GamePanel.MAX_SCREEN_ROW][GamePanel.MAX_SCREEN_COLUMN];

        this.getTilesImages();
        this.loadMap("/res/map/map.txt");
    }

    public void getTilesImages() {
        tiles[0] = new Tile();
        tiles[0].setImage(AssetManager.getImage("/res/tiles/ground.png"));

        tiles[1] = new Tile();
        tiles[1].setImage(AssetManager.getImage("/res/tiles/brick.png"));
        tiles[1].setCollision(true);

        tiles[2] = new Tile();
        tiles[2].setImage(AssetManager.getImage("/res/tiles/water.png"));
        tiles[2].setCollision(true);
    }

    public void loadMap(String filePath) {
        InputStream fileStream = getClass().getResourceAsStream(filePath);
        if (fileStream == null) {
            System.err.println("Fichier de carte introuvable : " + filePath);
            return;
        }

        try (Scanner scanner = new Scanner(fileStream)) {
            for (int row = 0; row < GamePanel.MAX_SCREEN_ROW; row++) {
                for (int col = 0; col < GamePanel.MAX_SCREEN_COLUMN; col++) {
                    mapTileNum[row][col] = scanner.nextInt();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void render(Graphics2D g2) {
        for (int row = 0; row < GamePanel.MAX_SCREEN_ROW; row++) {
            for (int col = 0; col < GamePanel.MAX_SCREEN_COLUMN; col++) {
                int tileNum = mapTileNum[row][col];
                int x = col * GamePanel.TILE_SIZE;
                int y = row * GamePanel.TILE_SIZE;

                if (tiles[tileNum] != null && tiles[tileNum].getImage() != null) {
                    g2.drawImage(tiles[tileNum].getImage(), x, y, GamePanel.TILE_SIZE, GamePanel.TILE_SIZE, null);
                }
            }
        }
    }

    public Tile[] getTiles() {
        return tiles;
    }

    public int[][] getMapTileNum() {
        return mapTileNum;
    }
}