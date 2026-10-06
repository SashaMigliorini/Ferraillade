package main;

class Main {
    static void main() {
        Window window = new Window();
        GamePanel gamePanel = new GamePanel();
        window.addGamePanel(gamePanel);
        window.packView();
    }
}