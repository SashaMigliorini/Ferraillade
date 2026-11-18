package weapon;

import main.GamePanel;

import java.util.ArrayList;
import java.util.List;

/**
 * Clumsy Roger : vieux tromblon rafistolé au scotch, tellement mal fichu qu'il crache ses plombs dans toutes les directions.
 * Courte portée, mais idéal pour se dégager quand les monstres encerclent le joueur.
 */
public class ClumsyRoger extends Weapon {
    private static final int DEGATS = 2;
    // Un coup toutes les 60 images (1 seconde)
    private static final int DELAI_TIR = 60;
    private static final double PORTEE = 4 * GamePanel.TILE_SIZE;
    private static final int NB_PLOMBS = 8;

    public ClumsyRoger() {
        super("Clumsy Roger", DEGATS, DELAI_TIR, PORTEE, "/res/weapon/clumsy_roger.png");
    }

    /**
     * Répartit NB_PLOMBS plombs régulièrement sur un tour complet, le premier partant dans l'axe visé
     * @param angleVise l'angle visé en radians
     * @return l'angle de chaque plomb
     */
    @Override
    protected List<Double> anglesDesBalles(double angleVise) {
        double ecart = 2 * Math.PI / NB_PLOMBS;
        List<Double> angles = new ArrayList<>(NB_PLOMBS);
        for (int i = 0; i < NB_PLOMBS; i++) {
            angles.add(angleVise + i * ecart);
        }
        return angles;
    }
}
