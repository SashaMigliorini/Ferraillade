package main;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Window window = new Window();
            GamePanel gamePanel = new GamePanel();

            window.addGamePanel(gamePanel);
            window.packView();

            gamePanel.startGameThread();
        });
    }
}