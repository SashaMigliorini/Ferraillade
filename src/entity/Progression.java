package entity;

/**
 * Progression du joueur façon Borderlands 2 : niveau (1 à 80), expérience, niveaux de surpuissance
 * (Overpower, OP 0 à 10) et mode de partie.
 * <ul>
 *     <li>Les ennemis ont eux aussi un niveau : leurs PV et dégâts croissent de 13 % par niveau, et leur expérience
 *     vaut xpBase × multiplicateur d'archétype × niveau^1,8 × pénalité d'écart de niveau.</li>
 *     <li>Le niveau effectif (niveau + OP) fait croître les statistiques de 13 % par niveau.</li>
 *     <li>L'expérience est cumulée depuis le niveau 1 : atteindre le niveau n demande 60·n^2,8 − 60 points.</li>
 *     <li>Les niveaux OP ne se débloquent et ne se choisissent qu'au niveau 80.</li>
 *     <li>Les dégâts infligés à un ennemi de plus haut niveau baissent selon le niveau réel, pas le niveau OP.</li>
 * </ul>
 * La classe ne dépend d'aucun élément graphique : elle est testable seule. Un écouteur est prévenu
 * à chaque changement du niveau effectif, pour que le joueur mette ses PV à jour.
 */
public class Progression {
    /**
     * Modes de partie, du plus facile au plus difficile (Normal, Tonton du Barbecue, Roi du Camping Ultime)
     */
    public enum ModePartie {
        NORMAL,
        TONTON_DU_BARBECUE,
        ROI_DU_CAMPING_ULTIME
    }

    private static final int NIVEAU_MAX_PERSONNAGE = 80;
    private static final int NIVEAU_OVERPOWER_MAX = 10;
    // Chaque niveau effectif multiplie les statistiques par 1,13
    private static final double BASE_CROISSANCE_EXPONENTIELLE = 1.13;
    // Premier niveau qui rapporte un point de compétence : niveau - 5 points au total
    private static final int NIVEAUX_SANS_POINT_DE_COMPETENCE = 5;
    // Pénalité d'écart de niveau : × 0,88 par niveau d'écart, jamais sous 5 % des dégâts
    private static final double PENALITE_PAR_NIVEAU_ECART = 0.88;
    private static final double MULTIPLICATEUR_DEGATS_MINIMUM = 0.05;
    // Expérience d'un ennemi de niveau 1 d'archétype × 1 : XP = xpBase × archétype × niveau^1,8 × pénalité
    public static final double EXPERIENCE_BASE_ENNEMI = 60;
    private static final double EXPOSANT_EXPERIENCE_ENNEMI = 1.8;
    // Pénalité d'expérience contre un ennemi plus faible : × 0,88 par niveau d'écart, jamais sous 5 %
    private static final double PENALITE_EXPERIENCE_PAR_NIVEAU = 0.88;
    private static final double MULTIPLICATEUR_EXPERIENCE_MINIMUM = 0.05;

    private final int pvMaxBase;
    private final int degatsMeleeBase;
    private int niveau = 1;
    private int niveauOverpower = 0;
    private int niveauOverpowerDebloque = 0;
    // Expérience cumulée depuis le niveau 1
    private long experienceActuelle = 0;
    private ModePartie modeActuel;
    private Runnable ecouteurNiveauEffectif = () -> { };

    /**
     * Progression au niveau 1, sans expérience ni OP, en mode Normal
     * @param pvMaxBase les PV maximum au niveau effectif 1
     * @param degatsMeleeBase les dégâts de corps à corps au niveau effectif 1
     */
    public Progression(int pvMaxBase, int degatsMeleeBase) {
        this(pvMaxBase, degatsMeleeBase, ModePartie.NORMAL);
    }

    /**
     * Progression au niveau 1, sans expérience ni OP, dans le mode de partie donné
     * @param pvMaxBase les PV maximum au niveau effectif 1
     * @param degatsMeleeBase les dégâts de corps à corps au niveau effectif 1
     * @param mode le mode de partie
     */
    public Progression(int pvMaxBase, int degatsMeleeBase, ModePartie mode) {
        this.pvMaxBase = pvMaxBase;
        this.degatsMeleeBase = degatsMeleeBase;
        setModeActuel(mode);
    }

    /**
     * Expérience cumulée qu'il faut avoir gagnée pour atteindre un niveau : 60·n^2,8 − 60, arrondi à l'inférieur
     * @param niveauVise le niveau visé (1 donne 0)
     * @return l'expérience totale requise
     */
    public static long experienceRequisePourNiveau(int niveauVise) {
        return (long) Math.floor(60 * Math.pow(niveauVise, 2.8) - 60);
    }

    /**
     * Applique la croissance de 13 % par niveau à une statistique : base × 1,13^(niveau − 1), arrondi, au moins 1.
     * Sert aux PV et aux dégâts des ennemis selon leur niveau.
     * @param statistiqueBase la valeur au niveau 1
     * @param niveauVise le niveau (1 ou plus)
     * @return la statistique au niveau donné
     */
    public static int statistiqueAuNiveau(int statistiqueBase, int niveauVise) {
        return Math.max(1, (int) Math.round(statistiqueBase * Math.pow(BASE_CROISSANCE_EXPONENTIELLE, niveauVise - 1)));
    }

    /**
     * Expérience brute d'un ennemi, avant la pénalité d'écart de niveau : xpBase × archétype × niveau^1,8
     * @param multiplicateurArchetype le multiplicateur propre à l'espèce de l'ennemi
     * @param niveauEnnemi le niveau de l'ennemi
     * @return l'expérience brute, arrondie
     */
    public static long experienceEnnemi(double multiplicateurArchetype, int niveauEnnemi) {
        return Math.round(EXPERIENCE_BASE_ENNEMI * multiplicateurArchetype
                * Math.pow(niveauEnnemi, EXPOSANT_EXPERIENCE_ENNEMI));
    }

    /**
     * Pénalité d'écart de niveau sur l'expérience : 1 contre un ennemi de niveau égal ou supérieur
     * au niveau effectif, sinon 0,88^écart, au moins 0,05
     * @param niveauEnnemi le niveau de l'ennemi tué
     * @return le facteur à appliquer à l'expérience, entre 0,05 et 1
     */
    public double getPenaliteEcartNiveau(int niveauEnnemi) {
        int ecart = getNiveauEffectif() - niveauEnnemi;
        if (ecart <= 0) {
            return 1.0;
        }
        return Math.max(MULTIPLICATEUR_EXPERIENCE_MINIMUM, Math.pow(PENALITE_EXPERIENCE_PAR_NIVEAU, ecart));
    }

    /**
     * Ajoute de l'expérience et fait monter de niveau autant de fois que nécessaire.
     * Au niveau 80, plus aucune expérience n'est gagnée : le surplus qui ferait dépasser le palier du niveau 80 est perdu.
     * @param quantite l'expérience gagnée (positive ou nulle)
     * @throws IllegalArgumentException si la quantité est négative
     */
    public void ajouterExperience(long quantite) {
        if (quantite < 0) {
            throw new IllegalArgumentException("Expérience négative : " + quantite);
        }
        if (niveau == NIVEAU_MAX_PERSONNAGE) {
            return;
        }
        int niveauAvant = niveau;
        long plafond = experienceRequisePourNiveau(NIVEAU_MAX_PERSONNAGE);
        // Addition plafonnée pour ne jamais déborder d'un long
        setExperienceActuelle(Math.min(plafond, experienceActuelle + Math.min(quantite, plafond)));
        while (niveau < NIVEAU_MAX_PERSONNAGE && experienceActuelle >= experienceRequisePourNiveau(niveau + 1)) {
            setNiveau(niveau + 1);
        }
        if (niveau != niveauAvant) {
            ecouteurNiveauEffectif.run();
        }
    }

    /**
     * Débloque le niveau OP suivant (sans le sélectionner)
     * @throws IllegalStateException si le joueur n'est pas niveau 80 ou si les 10 niveaux OP sont déjà débloqués
     */
    public void debloquerNiveauOverpowerSuivant() {
        exigerNiveauMaximum();
        if (niveauOverpowerDebloque >= NIVEAU_OVERPOWER_MAX) {
            throw new IllegalStateException("Tous les niveaux OP sont déjà débloqués");
        }
        setNiveauOverpowerDebloque(niveauOverpowerDebloque + 1);
    }

    /**
     * Sélectionne un niveau OP déjà débloqué (0 pour revenir sans OP)
     * @param niveauOverpowerVise le niveau OP voulu, entre 0 et le niveau OP débloqué
     * @throws IllegalStateException si le joueur n'est pas niveau 80
     * @throws IllegalArgumentException si le niveau OP est hors de [0, niveau OP débloqué]
     */
    public void choisirNiveauOverpower(int niveauOverpowerVise) {
        exigerNiveauMaximum();
        if (niveauOverpowerVise < 0 || niveauOverpowerVise > niveauOverpowerDebloque) {
            throw new IllegalArgumentException("Niveau OP " + niveauOverpowerVise
                    + " hors de [0, " + niveauOverpowerDebloque + "]");
        }
        if (niveauOverpowerVise != niveauOverpower) {
            setNiveauOverpower(niveauOverpowerVise);
            ecouteurNiveauEffectif.run();
        }
    }

    /**
     * Multiplicateur des dégâts infligés à un ennemi, selon l'écart avec le niveau réel du joueur
     * (le niveau OP n'aide pas) : 1 si l'ennemi n'est pas plus haut, sinon 0,88^écart, au moins 0,05
     * @param niveauEnnemi le niveau de l'ennemi
     * @return le facteur à appliquer aux dégâts, entre 0,05 et 1
     */
    public double getMultiplicateurDegatsInfliges(int niveauEnnemi) {
        if (niveauEnnemi <= niveau) {
            return 1.0;
        }
        return Math.max(MULTIPLICATEUR_DEGATS_MINIMUM, Math.pow(PENALITE_PAR_NIVEAU_ECART, niveauEnnemi - niveau));
    }

    /**
     * Avancement dans le niveau actuel : part de l'expérience gagnée entre le palier du niveau actuel
     * et celui du niveau suivant
     * @return de 0 (palier tout juste atteint) à 1 exclu ; 1 au niveau 80, où il n'y a plus rien à gagner
     */
    public double getAvancementNiveau() {
        if (niveau == NIVEAU_MAX_PERSONNAGE) {
            return 1.0;
        }
        long palierActuel = experienceRequisePourNiveau(niveau);
        long palierSuivant = experienceRequisePourNiveau(niveau + 1);
        return (double) (experienceActuelle - palierActuel) / (palierSuivant - palierActuel);
    }

    /**
     * Niveau qui détermine les statistiques : niveau réel + niveau OP
     * @return le niveau effectif, de 1 à 90
     */
    public int getNiveauEffectif() {
        return niveau + niveauOverpower;
    }

    /**
     * PV maximum au niveau effectif : PV de base × 1,13^(niveau effectif − 1), arrondis
     * @return les PV maximum
     */
    public int getPvMax() {
        return appliquerCroissance(pvMaxBase);
    }

    /**
     * Dégâts de corps à corps au niveau effectif : dégâts de base × 1,13^(niveau effectif − 1), arrondis
     * @return les dégâts de corps à corps
     */
    public int getDegatsMelee() {
        return appliquerCroissance(degatsMeleeBase);
    }

    /**
     * Points de compétence gagnés : niveau − 5, jamais négatif. Ils dépendent du niveau réel uniquement
     * et s'arrêtent donc à 75 au niveau 80, quel que soit le niveau OP.
     * @return le nombre de points de compétence
     */
    public int getPointsCompetence() {
        return Math.max(0, niveau - NIVEAUX_SANS_POINT_DE_COMPETENCE);
    }

    /**
     * Getter du niveau réel
     * @return le niveau, de 1 à 80
     */
    public int getNiveau() {
        return niveau;
    }

    /**
     * Getter du niveau OP sélectionné
     * @return le niveau OP, de 0 au niveau OP débloqué
     */
    public int getNiveauOverpower() {
        return niveauOverpower;
    }

    /**
     * Getter du plus haut niveau OP débloqué
     * @return le niveau OP débloqué, de 0 à 10
     */
    public int getNiveauOverpowerDebloque() {
        return niveauOverpowerDebloque;
    }

    /**
     * Getter de l'expérience cumulée depuis le niveau 1
     * @return l'expérience actuelle
     */
    public long getExperienceActuelle() {
        return experienceActuelle;
    }

    /**
     * Getter du mode de partie
     * @return le mode actuel
     */
    public ModePartie getModeActuel() {
        return modeActuel;
    }

    /**
     * Enregistre l'objet à prévenir quand le niveau effectif change (montée de niveau ou changement d'OP)
     * @param ecouteur l'action à lancer
     */
    public void setEcouteurNiveauEffectif(Runnable ecouteur) {
        this.ecouteurNiveauEffectif = ecouteur;
    }

    /**
     * Applique la croissance exponentielle du niveau effectif à une statistique de base
     */
    private int appliquerCroissance(int statistiqueBase) {
        return (int) Math.round(statistiqueBase * Math.pow(BASE_CROISSANCE_EXPONENTIELLE, getNiveauEffectif() - 1));
    }

    /**
     * Refuse les opérations OP tant que le joueur n'a pas atteint le niveau maximum
     */
    private void exigerNiveauMaximum() {
        if (niveau != NIVEAU_MAX_PERSONNAGE) {
            throw new IllegalStateException("Les niveaux OP demandent le niveau " + NIVEAU_MAX_PERSONNAGE
                    + " (niveau actuel : " + niveau + ")");
        }
    }

    private void setNiveau(int niveau) {
        this.niveau = niveau;
    }

    private void setNiveauOverpower(int niveauOverpower) {
        this.niveauOverpower = niveauOverpower;
    }

    private void setNiveauOverpowerDebloque(int niveauOverpowerDebloque) {
        this.niveauOverpowerDebloque = niveauOverpowerDebloque;
    }

    private void setExperienceActuelle(long experienceActuelle) {
        this.experienceActuelle = experienceActuelle;
    }

    private void setModeActuel(ModePartie modeActuel) {
        this.modeActuel = modeActuel;
    }
}
