package entity;

/**
 * Direction vers laquelle une entité est tournée, avec le suffixe utilisé dans le nom de ses sprites
 */
public enum Direction {
    HAUT("up"),
    BAS("down"),
    GAUCHE("left"),
    DROITE("right");

    private final String suffixe;

    Direction(String suffixe) {
        this.suffixe = suffixe;
    }

    /**
     * Getter du suffixe des fichiers de sprites (ex. "up" pour ferrailleur_up_1.png)
     * @return le suffixe
     */
    public String getSuffixe() {
        return suffixe;
    }

    /**
     * Déduit la direction d'un déplacement ; le vertical l'emporte sur l'horizontal en diagonale
     * @param dx composante horizontale du déplacement
     * @param dy composante verticale du déplacement
     * @param parDefaut la direction renvoyée si le déplacement est nul
     * @return la direction correspondante
     */
    public static Direction depuis(double dx, double dy, Direction parDefaut) {
        if (dy < 0) {
            return HAUT;
        }
        if (dy > 0) {
            return BAS;
        }
        if (dx < 0) {
            return GAUCHE;
        }
        if (dx > 0) {
            return DROITE;
        }
        return parDefaut;
    }
}
