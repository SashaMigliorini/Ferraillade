package entity;

/**
 * Espèces de monstres : sprites et caractéristiques de combat au niveau 1
 * (PV et dégâts croissent ensuite avec le niveau du monstre, voir Progression.statistiqueAuNiveau).
 * Ajouter une espèce revient à ajouter une constante, sans toucher à la classe Monstre.
 */
public enum TypeMonstre {
    // Blob à un œil : lent et plutôt résistant
    GLOUTON("monstre", 2.5, 5, 1, 60, 1.0),
    // Bandit masqué : vitesse moyenne, frappe fort mais lentement
    PILLARD("pillard", 3.0, 6, 2, 75, 1.3),
    // Bête blindée : rapide et fragile, mord souvent
    CROCARD("crocard", 4.0, 3, 1, 40, 0.75);

    private final String sprites;
    private final double vitesse;
    private final int pvMax;
    private final int degats;
    private final int delaiAttaque;
    private final double multiplicateurExperience;

    /**
     * @param sprites le nom du dossier de sprites dans /res/
     * @param vitesse les pixels parcourus par image
     * @param pvMax les points de vie au niveau 1
     * @param degats les PV retirés au joueur à chaque attaque, au niveau 1
     * @param delaiAttaque le nombre d'images entre deux attaques (60 = 1 seconde)
     * @param multiplicateurExperience le multiplicateur d'archétype de l'expérience rapportée
     */
    TypeMonstre(String sprites, double vitesse, int pvMax, int degats, int delaiAttaque, double multiplicateurExperience) {
        this.sprites = sprites;
        this.vitesse = vitesse;
        this.pvMax = pvMax;
        this.degats = degats;
        this.delaiAttaque = delaiAttaque;
        this.multiplicateurExperience = multiplicateurExperience;
    }

    /**
     * Getter du dossier de sprites
     * @return le nom du dossier dans /res/
     */
    public String getSprites() {
        return sprites;
    }

    /**
     * Getter de la vitesse
     * @return les pixels parcourus par image
     */
    public double getVitesse() {
        return vitesse;
    }

    /**
     * Getter des points de vie au niveau 1
     * @return les PV maximum au niveau 1
     */
    public int getPvMax() {
        return pvMax;
    }

    /**
     * Getter des dégâts infligés à chaque attaque, au niveau 1
     * @return les PV retirés au joueur au niveau 1
     */
    public int getDegats() {
        return degats;
    }

    /**
     * Getter du délai entre deux attaques
     * @return le nombre d'images entre deux attaques
     */
    public int getDelaiAttaque() {
        return delaiAttaque;
    }

    /**
     * Getter du multiplicateur d'archétype de l'expérience (1 = expérience de base)
     * @return le multiplicateur de l'espèce
     */
    public double getMultiplicateurExperience() {
        return multiplicateurExperience;
    }
}
