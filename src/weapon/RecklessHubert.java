package weapon;

import main.GamePanel;

import java.util.ArrayList;
import java.util.List;

/**
 * Reckless Hubert : pistolet lourd à double canon qui crache plusieurs balles en éventail à chaque tir,
 * au prix d'une cadence lente
 */
public class RecklessHubert extends Weapon {
    private static final int DEGATS = 2;
    // Une salve toutes les 45 images (0,75 seconde)
    private static final int DELAI_TIR = 45;
    private static final double PORTEE = 10 * GamePanel.TILE_SIZE;
    private static final int NB_BALLES = 3;
    // Écart entre deux balles voisines de l'éventail
    private static final double ECART = Math.toRadians(10);

    public RecklessHubert() {
        super("Reckless Hubert", DEGATS, DELAI_TIR, PORTEE, "/res/weapon/reckless_hubert.png");
    }

    /**
     * Répartit NB_BALLES balles en éventail, centré sur l'angle visé
     * @param angleVise l'angle visé en radians
     * @return l'angle de chaque balle, de la plus à gauche à la plus à droite de l'éventail
     */
    @Override
    protected List<Double> anglesDesBalles(double angleVise) {
        List<Double> angles = new ArrayList<>(NB_BALLES);
        double premier = angleVise - ECART * (NB_BALLES - 1) / 2;
        for (int i = 0; i < NB_BALLES; i++) {
            angles.add(premier + i * ECART);
        }
        return angles;
    }
}
