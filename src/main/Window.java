package main;

import javax.swing.*;

public class Window {
    public final JFrame view;

    public Window(){
        this.view = new JFrame();
        view.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        view.setResizable(false);
        view.setTitle("2D adventure");
        view.setLocationRelativeTo(null);
        view.setVisible(true);
    }

    public void addGamePanel(GamePanel g) {
        this.view.add(g);
    }

    public void packView() {
        this.view.pack();
    }
}
