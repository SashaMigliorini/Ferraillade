package main;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {
    public static final int ORIGINAL_TITLE_SIZE = 32;
    public static final int SCALE = 2;
    public static final int TITLE_SIZE = ORIGINAL_TITLE_SIZE * SCALE;
    public static final int MAX_SCREEN_COLUMN = 16;
    public static final int MAX_SCREEN_ROW = 12;
    public static final int SCREEN_WIDTH = TITLE_SIZE * MAX_SCREEN_COLUMN;
    public static final int SCREEN_HEIGHT = TITLE_SIZE * MAX_SCREEN_ROW;

    public GamePanel(){
        this.setPreferredSize(new Dimension(SCREEN_WIDTH,SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
    }
}
