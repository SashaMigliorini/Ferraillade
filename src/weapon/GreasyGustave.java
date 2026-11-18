package weapon;

import main.GamePanel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Greasy Gustave : fusil à pompe graisseux qui projette une gerbe de plombs en large éventail.
 * Dévastateur à bout portant, inutile de loin, et lent à réarmer.
 */
public class GreasyGustave extends Weapon {
    private static final int DEGATS = 1;
    // Un coup toutes les 70 images (environ 1,2 seconde) : le temps de pomper
    private static final int DELAI_TIR = 70;
    private static final double PORTEE = 5 * GamePanel.TILE_SIZE;
    private static final int NB_PLOMBS = 7;
    // Ouverture totale de la gerbe
    private static final double OUVERTURE = Math.toRadians(40);
    // Décalage aléatoire de chaque plomb, pour que deux tirs ne soient jamais identiques
    private static final double ALEA = Math.toRadians(3);

    public GreasyGustave() {
        super("Greasy Gustave", DEGATS, DELAI_TIR, PORTEE, "/res/weapon/greasy_gustave.png");
    }

    /**
     * Répartit NB_PLOMBS plombs régulièrement sur l'ouverture, centrés sur l'angle visé,
     * chacun légèrement dévié au hasard
     * @param angleVise l'angle visé en radians
     * @return l'angle de chaque plomb
     */
    @Override
    protected List<Double> anglesDesBalles(double angleVise) {
        ThreadLocalRandom aleatoire = ThreadLocalRandom.current();
        double ecart = OUVERTURE / (NB_PLOMBS - 1);
        double premier = angleVise - OUVERTURE / 2;
        List<Double> angles = new ArrayList<>(NB_PLOMBS);
        for (int i = 0; i < NB_PLOMBS; i++) {
            angles.add(premier + i * ecart + aleatoire.nextDouble(-ALEA, ALEA));
        }
        return angles;
    }
}
