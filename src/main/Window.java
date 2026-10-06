package main;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

public class Window {
    private final JFrame view;

    public Window() {
        this.view = new JFrame("2D Adventure");
        this.view.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.view.setResizable(false);
    }

    public void addGamePanel(GamePanel g) {
        this.view.add(g);
    }

    public void packView() {
        this.view.pack();
        this.view.setLocationRelativeTo(null);
        this.view.setVisible(true);
    }
}