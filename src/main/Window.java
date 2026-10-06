package main;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

/**
 * Fenêtre de l'application
 */
public class Window {
    private final JFrame view;

    public Window() {
        this.view = new JFrame("2D Adventure");
        this.view.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.view.setResizable(false);
    }

    /**
     * Ajoute un objet de type GamePanel à la fenêtre
     * @param g the GamePanel to be added to the window
     */
    public void addGamePanel(GamePanel g) {
        this.view.add(g);
    }

    /**
     * Méthode qui ajuste la taille de la fenêtre et la centre à l'écran
     */
    public void packView() {
        this.view.pack();
        this.view.setLocationRelativeTo(null);
        this.view.setVisible(true);
    }
}