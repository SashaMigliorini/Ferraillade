package weapon;

import main.GamePanel;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Drunken Raymond : pistolet-mitrailleur dont le chargeur est une canette de bière.
 * Arrose à une cadence folle, mais titube tellement que les balles partent un peu n'importe où.
 */
public class DrunkenRaymond extends Weapon {
    private static final int DEGATS = 1;
    // Une balle toutes les 4 images (15 tirs par seconde)
    private static final int DELAI_TIR = 4;
    private static final double PORTEE = 7 * GamePanel.TILE_SIZE;
    // Dispersion maximale de chaque balle de part et d'autre de la visée
    private static final double DISPERSION = Math.toRadians(14);

    public DrunkenRaymond() {
        super("Drunken Raymond", DEGATS, DELAI_TIR, PORTEE, "/res/weapon/drunken_raymond.png");
    }

    /**
     * Tire une seule balle, déviée au hasard dans la limite de DISPERSION
     * @param angleVise l'angle visé en radians
     * @return l'angle de l'unique balle
     */
    @Override
    protected List<Double> anglesDesBalles(double angleVise) {
        return List.of(angleVise + ThreadLocalRandom.current().nextDouble(-DISPERSION, DISPERSION));
    }
}
