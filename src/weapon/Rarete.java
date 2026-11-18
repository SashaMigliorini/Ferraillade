package weapon;

import java.awt.Color;
import java.util.Random;

/**
 * Rareté d'une arme, tirée quand elle sort d'un coffre :
 * - commune : l'arme de base ;
 * - rare (vert) : plus de dégâts ;
 * - épique (violet) : un effet supplémentaire, sans dégâts en plus ;
 * - mythique (orange) : plus de dégâts et un effet supplémentaire.
 */
public enum Rarete {
    COMMUN("Commun", new Color(0xf0, 0xf0, 0xf0), 1.0, false, 50),
    RARE("Rare", new Color(0x4c, 0xd1, 0x37), 1.5, false, 30),
    EPIQUE("Epique", new Color(0xa3, 0x4c, 0xe0), 1.0, true, 15),
    MYTHIQUE("Mythique", new Color(0xff, 0x8c, 0x1a), 2.5, true, 5);

    private final String nom;
    private final Color couleur;
    private final double multiplicateurDegats;
    private final boolean avecEffet;
    // Chances de tirage, sur 100 au total
    private final int chance;

    /**
     * @param nom le nom affiché
     * @param couleur la couleur du halo au sol et du nom dans le HUD
     * @param multiplicateurDegats le facteur appliqué aux dégâts de base (arrondi au-dessus)
     * @param avecEffet true si l'arme gagne un Effet
     * @param chance les chances de tirage sur 100
     */
    Rarete(String nom, Color couleur, double multiplicateurDegats, boolean avecEffet, int chance) {
        this.nom = nom;
        this.couleur = couleur;
        this.multiplicateurDegats = multiplicateurDegats;
        this.avecEffet = avecEffet;
        this.chance = chance;
    }

    /**
     * Getter du nom affiché
     * @return le nom de la rareté
     */
    public String getNom() {
        return nom;
    }

    /**
     * Getter de la couleur de la rareté
     * @return la couleur
     */
    public Color getCouleur() {
        return couleur;
    }

    /**
     * Indique si une arme de cette rareté gagne un effet supplémentaire
     * @return true pour épique et mythique
     */
    public boolean aUnEffet() {
        return avecEffet;
    }

    /**
     * Calcule les dégâts d'une balle selon la rareté
     * @param degatsBase les dégâts de la version commune
     * @return les dégâts multipliés, arrondis à l'entier supérieur
     */
    public int appliquer(int degatsBase) {
        return (int) Math.ceil(degatsBase * multiplicateurDegats);
    }

    /**
     * Tire une rareté au hasard selon les chances de chacune
     * @param random la source de hasard
     * @return la rareté tirée
     */
    public static Rarete tirer(Random random) {
        int tirage = random.nextInt(100);
        for (Rarete rarete : values()) {
            tirage -= rarete.chance;
            if (tirage < 0) {
                return rarete;
            }
        }
        return COMMUN;
    }
}
