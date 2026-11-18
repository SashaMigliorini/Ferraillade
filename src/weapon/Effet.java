package weapon;

import java.awt.Color;
import java.util.Random;

/**
 * Effet supplémentaire d'une arme épique ou mythique. Les balles prennent la couleur de l'effet.
 */
public enum Effet {
    // Tant que l'arme est en main, le joueur régénère ses PV petit à petit
    GUERISON("Guerison", new Color(0xc0, 0x3a, 0x7a), new Color(0xff, 0xc8, 0xe0)),
    // Chaque monstre tué rend des PV au joueur, avec une animation de croix vertes
    SOIN("Soin", new Color(0x2a, 0xa0, 0x50), new Color(0xc8, 0xff, 0xd4)),
    // Le monstre touché brûle : il perd des PV pendant quelques secondes
    FEU("Feu", new Color(0xc8, 0x3c, 0x14), new Color(0xff, 0xd2, 0x50)),
    // Un arc électrique saute du monstre touché au monstre le plus proche
    ELECTRIQUE("Electrique", new Color(0x28, 0x8c, 0xff), new Color(0xdc, 0xf5, 0xff)),
    // Le monstre touché est rongé : ralenti et perd des PV pendant quelques secondes
    ACIDE("Acide", new Color(0x3c, 0xa0, 0x28), new Color(0xbe, 0xff, 0x78));

    private final String nom;
    private final Color contourBalle;
    private final Color coeurBalle;

    /**
     * @param nom le nom affiché
     * @param contourBalle la couleur du bord des balles
     * @param coeurBalle la couleur du centre des balles
     */
    Effet(String nom, Color contourBalle, Color coeurBalle) {
        this.nom = nom;
        this.contourBalle = contourBalle;
        this.coeurBalle = coeurBalle;
    }

    /**
     * Getter du nom affiché
     * @return le nom de l'effet
     */
    public String getNom() {
        return nom;
    }

    /**
     * Getter de la couleur du bord des balles
     * @return la couleur
     */
    public Color getContourBalle() {
        return contourBalle;
    }

    /**
     * Getter de la couleur du centre des balles
     * @return la couleur
     */
    public Color getCoeurBalle() {
        return coeurBalle;
    }

    /**
     * Tire un effet au hasard, tous ayant la même chance
     * @param random la source de hasard
     * @return l'effet tiré
     */
    public static Effet tirer(Random random) {
        Effet[] effets = values();
        return effets[random.nextInt(effets.length)];
    }
}
