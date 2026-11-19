package entity;

/**
 * Espèces de boss : des ennemis de 2x2 cases, avec leurs sprites et leurs caractéristiques de combat au niveau 1
 * (PV et dégâts croissent ensuite avec le niveau du boss, voir Progression.statistiqueAuNiveau).
 * Ajouter un boss revient à ajouter une constante et un dossier de sprites, sans toucher à la classe BossGeant.
 */
public enum TypeBoss {
    // Araignée géante : le boss de chaque carte, lente mais coriace
    ARAIGNEE("araignee", 2.0, 60, 3, 60, 6.0),
    // Seigneur de guerre en armure : le boss final, seul dans sa salle, plus rapide et bien plus résistant
    BOSS_FINAL("boss", 2.5, 150, 5, 60, 15.0);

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
    TypeBoss(String sprites, double vitesse, int pvMax, int degats, int delaiAttaque, double multiplicateurExperience) {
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
