package main;

import music.PlayerMusic;

import javax.swing.SwingUtilities;

/**
 * Point d'entrée du jeu
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Window window = new Window();
            GamePanel gamePanel = new GamePanel();
            window.addGamePanel(gamePanel);
            window.packView();
            gamePanel.startGameThread();
            new PlayerMusic();
        });
    }
}