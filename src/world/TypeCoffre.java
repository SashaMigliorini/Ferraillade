package world;

/**
 * Espèces de coffres : chacune a un sprite fermé et un sprite ouvert dans /res/coffre/,
 * et occupe une ou plusieurs cases côte à côte sur la carte
 */
public enum TypeCoffre {
    BOIS("bois", 1),
    METAL("metal", 1),
    OR("or", 1),
    // Sprite de 32 pixels de large : deux cases, pour garder la même taille de pixel que les autres
    ROUGE("rouge", 2);

    private final String nom;
    private final int largeurCases;

    TypeCoffre(String nom, int largeurCases) {
        this.nom = nom;
        this.largeurCases = largeurCases;
    }

    /**
     * Nombre de cases occupées par le coffre, vers la droite à partir de sa case d'origine
     * @return la largeur en cases
     */
    public int getLargeurCases() {
        return largeurCases;
    }

    /**
     * Chemin du sprite du coffre selon son état
     * @param ouvert true pour le sprite ouvert
     * @return le chemin de la ressource dans le classpath
     */
    public String sprite(boolean ouvert) {
        return "/res/coffre/coffre_" + nom + (ouvert ? "_ouvert" : "_ferme") + ".png";
    }
}
