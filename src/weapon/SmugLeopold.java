package weapon;

import main.GamePanel;
import math.Vector2D;

import java.util.ArrayList;
import java.util.List;

/**
 * Smug Leopold : le revolver plaqué or du boss final, qu'il lâche en mourant. Unique, toujours mythique,
 * et complètement déséquilibré : il tire 20 fois par seconde un éventail de BALLES_PAR_TIR balles dorées
 * qui traquent les monstres, traversent murs et ennemis et appliquent tous les effets à la fois.
 * Tous les TIRS_PAR_SALVE tirs, il ajoute une couronne de NB_BALLES_COURONNE balles tout autour du joueur.
 * Tant qu'il est en main, il soigne le joueur comme une arme à effet Guérison.
 */
public class SmugLeopold extends Weapon {
    private static final int DEGATS = 12;
    // Un tir toutes les 3 images (20 tirs par seconde)
    private static final int DELAI_TIR = 3;
    private static final double PORTEE = 25 * GamePanel.TILE_SIZE;
    // Le Directeur ne se contente pas du niveau du joueur : son arme a toujours quelques niveaux d'avance
    private static final int BONUS_NIVEAUX = 5;
    private static final int BALLES_PAR_TIR = 3;
    // Écart entre deux balles de l'éventail
    private static final double ECART_EVENTAIL = Math.toRadians(10);
    private static final int TIRS_PAR_SALVE = 8;
    private static final int NB_BALLES_COURONNE = 24;

    // Nombre de tirs depuis la dernière couronne
    private int compteurTirs = 0;

    public SmugLeopold() {
        super("Smug Leopold", DEGATS, DELAI_TIR, PORTEE, "/res/weapon/smug_leopold.png");
        super.avecRarete(Rarete.MYTHIQUE, null);
    }

    /**
     * L'arme du boss reste mythique quoi qu'on lui demande
     * @param rarete ignorée
     * @param effet ignoré : l'arme a déjà tous les effets
     * @return l'arme elle-même
     */
    @Override
    public Weapon avecRarete(Rarete rarete, Effet effet) {
        return super.avecRarete(Rarete.MYTHIQUE, null);
    }

    /**
     * Fixe le niveau de l'arme avec BONUS_NIVEAUX niveaux d'avance
     * @param niveau le niveau du joueur au moment où l'arme apparaît
     * @return l'arme elle-même
     */
    @Override
    public Weapon avecNiveau(int niveau) {
        return super.avecNiveau(niveau + BONUS_NIVEAUX);
    }

    /**
     * L'arme a tous les effets à la fois, Guérison comprise
     * @param recherche l'effet cherché
     * @return toujours true
     */
    @Override
    public boolean aEffet(Effet recherche) {
        return true;
    }

    @Override
    public String getNomEffet() {
        return "Tous les effets";
    }

    /**
     * Fabrique une balle dorée : chercheuse, perforante, qui traverse les murs et applique tous les effets
     * @param depart le point de départ, en coordonnées monde
     * @param angle la direction de la balle en radians
     * @return la balle dorée
     */
    @Override
    protected Balle creerBalle(Vector2D depart, double angle) {
        return new BalleDoree(depart, angle, getDegats(), getPortee());
    }

    /**
     * Éventail de BALLES_PAR_TIR balles centré sur la visée, plus une couronne complète tous les TIRS_PAR_SALVE tirs
     * @param angleVise l'angle visé en radians
     * @return l'angle de chaque balle
     */
    @Override
    protected List<Double> anglesDesBalles(double angleVise) {
        List<Double> angles = new ArrayList<>(BALLES_PAR_TIR + NB_BALLES_COURONNE);
        double premier = angleVise - ECART_EVENTAIL * (BALLES_PAR_TIR - 1) / 2.0;
        for (int i = 0; i < BALLES_PAR_TIR; i++) {
            angles.add(premier + i * ECART_EVENTAIL);
        }
        if (++compteurTirs >= TIRS_PAR_SALVE) {
            compteurTirs = 0;
            double ecart = 2 * Math.PI / NB_BALLES_COURONNE;
            for (int i = 0; i < NB_BALLES_COURONNE; i++) {
                angles.add(angleVise + i * ecart);
            }
        }
        return angles;
    }
}
