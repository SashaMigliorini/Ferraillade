package weapon;

import main.GamePanel;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Filthy Norbert : fusil d'assaut encrassé qui crache des balles en rafale.
 * Faibles dégâts par balle, mais grande cadence et longue portée ; le canon sale le rend un peu imprécis.
 */
public class FilthyNorbert extends Weapon {
    private static final int DEGATS = 1;
    // Une balle toutes les 7 images (environ 8,5 tirs par seconde)
    private static final int DELAI_TIR = 7;
    private static final double PORTEE = 14 * GamePanel.TILE_SIZE;
    // Dispersion maximale de chaque balle de part et d'autre de la visée
    private static final double DISPERSION = Math.toRadians(4);

    public FilthyNorbert() {
        super("Filthy Norbert", DEGATS, DELAI_TIR, PORTEE, "/res/weapon/filthy_norbert.png");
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
