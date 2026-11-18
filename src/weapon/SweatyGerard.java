package weapon;

import main.GamePanel;

import java.util.List;

/**
 * Sweaty Gérard : fusil de précision qui transpire à grosses gouttes sous sa lunette.
 * Une seule balle parfaitement droite, très puissante et de très longue portée, mais une cadence de tortue.
 */
public class SweatyGerard extends Weapon {
    private static final int DEGATS = 6;
    // Un tir toutes les 90 images (1,5 seconde) : le temps de s'éponger le front
    private static final int DELAI_TIR = 90;
    private static final double PORTEE = 20 * GamePanel.TILE_SIZE;

    public SweatyGerard() {
        super("Sweaty Gerard", DEGATS, DELAI_TIR, PORTEE, "/res/weapon/sweaty_gerard.png");
    }

    /**
     * Tire une seule balle exactement dans l'axe visé
     * @param angleVise l'angle visé en radians
     * @return l'angle de l'unique balle
     */
    @Override
    protected List<Double> anglesDesBalles(double angleVise) {
        return List.of(angleVise);
    }
}
