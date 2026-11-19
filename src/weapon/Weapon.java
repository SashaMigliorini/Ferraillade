package weapon;

import asset.AssetManager;
import inventaire.Equipement;
import main.GamePanel;
import math.Vector2D;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe abstraite des armes : nom, dégâts, cadence de tir, portée et sprite.
 * Chaque arme fille définit la façon dont ses balles partent à chaque tir.
 */
public abstract class Weapon implements Equipement {
    // Une arme en main fait une demi-case, pour rester plus petite que le personnage
    public static final int TAILLE = GamePanel.TILE_SIZE / 2;
    // Chaque niveau de l'arme multiplie ses dégâts par 1,13, comme les statistiques du joueur
    private static final double CROISSANCE_DEGATS_PAR_NIVEAU = 1.13;

    private final String nom;
    private final int degats;
    private final int delaiTir;
    private final double portee;
    private final String cheminImage;
    private final BufferedImage image;
    // Version retournée, préparée une fois pour ne pas retourner l'image à chaque rendu
    private final BufferedImage imageMiroir;
    // Images restantes avant de pouvoir tirer à nouveau
    private int recharge = 0;
    private Rarete rarete = Rarete.COMMUN;
    // Effet supplémentaire des armes épiques et mythiques, null sinon
    private Effet effet = null;
    // Niveau du joueur quand l'arme est apparue : fixé une fois pour toutes
    private int niveau = 1;

    /**
     * @param nom le nom affiché de l'arme
     * @param degats les PV retirés par chaque balle
     * @param delaiTir le nombre d'images entre deux tirs (60 = 1 seconde)
     * @param portee la distance en pixels parcourue par une balle avant de disparaître
     * @param cheminImage le chemin du sprite dans les ressources (ex. "/res/weapon/...")
     */
    protected Weapon(String nom, int degats, int delaiTir, double portee, String cheminImage) {
        this.nom = nom;
        this.degats = degats;
        this.delaiTir = delaiTir;
        this.portee = portee;
        this.cheminImage = cheminImage;
        this.image = AssetManager.getImage(cheminImage, TAILLE, TAILLE);
        this.imageMiroir = AssetManager.getImageMiroir(cheminImage, TAILLE, TAILLE);
    }

    /**
     * Getter du nom de l'arme
     * @return le nom
     */
    @Override
    public String getNom() {
        return nom;
    }

    /**
     * Donne une rareté à l'arme. L'effet n'est gardé que si la rareté en apporte un (épique, mythique).
     * @param rarete la nouvelle rareté
     * @param effet l'effet supplémentaire (ignoré pour commun et rare)
     * @return l'arme elle-même, pour chaîner après le constructeur
     */
    public Weapon avecRarete(Rarete rarete, Effet effet) {
        this.rarete = rarete;
        this.effet = rarete.aUnEffet() ? effet : null;
        return this;
    }

    /**
     * Fixe le niveau de l'arme, normalement le niveau du joueur au moment où elle apparaît
     * @param niveau le niveau de l'arme (ramené à 1 s'il est plus petit)
     * @return l'arme elle-même, pour chaîner après le constructeur
     */
    public Weapon avecNiveau(int niveau) {
        this.niveau = Math.max(1, niveau);
        return this;
    }

    /**
     * Getter du niveau de l'arme
     * @return le niveau, 1 par défaut
     */
    public int getNiveau() {
        return niveau;
    }

    /**
     * Getter de la rareté de l'arme
     * @return la rareté (COMMUN par défaut)
     */
    @Override
    public Rarete getRarete() {
        return rarete;
    }

    /**
     * Getter de l'effet supplémentaire de l'arme
     * @return l'effet, ou null pour une arme commune ou rare
     */
    public Effet getEffet() {
        return effet;
    }

    /**
     * Indique si l'arme profite d'un effet donné (ex. Guérison tant qu'elle est en main)
     * @param recherche l'effet cherché
     * @return true si c'est l'effet de l'arme
     */
    public boolean aEffet(Effet recherche) {
        return effet == recherche;
    }

    /**
     * Nom de l'effet affiché dans le HUD et l'inventaire
     * @return le nom de l'effet, ou null si l'arme n'en a pas
     */
    public String getNomEffet() {
        return effet == null ? null : effet.getNom();
    }

    /**
     * Getter des dégâts infligés par chaque balle, rareté et niveau compris :
     * dégâts de la rareté × 1,13^(niveau − 1), arrondis, jamais sous 1
     * @return les PV retirés par balle
     */
    public int getDegats() {
        double multiplicateurNiveau = Math.pow(CROISSANCE_DEGATS_PAR_NIVEAU, niveau - 1);
        return Math.max(1, (int) Math.round(rarete.appliquer(degats) * multiplicateurNiveau));
    }

    /**
     * Getter du délai entre deux tirs
     * @return le nombre d'images entre deux tirs
     */
    public int getDelaiTir() {
        return delaiTir;
    }

    /**
     * Getter de la portée des balles
     * @return la distance en pixels avant qu'une balle ne disparaisse
     */
    public double getPortee() {
        return portee;
    }

    /**
     * Getter du chemin du sprite de l'arme, pour le dessiner à une autre taille (ex. dans l'inventaire)
     * @return le chemin dans les ressources
     */
    @Override
    public String getCheminImage() {
        return cheminImage;
    }

    /**
     * Getter du sprite de l'arme, orienté vers la droite et déjà à la taille TAILLE
     * @return l'image de l'arme
     */
    public BufferedImage getImage() {
        return image;
    }

    /**
     * Fait avancer le temps de recharge, à appeler à chaque image
     */
    public void update() {
        if (recharge > 0) {
            recharge--;
        }
    }

    /**
     * Indique si l'arme est prête à tirer
     * @return true si le temps de recharge est écoulé
     */
    public boolean peutTirer() {
        return recharge == 0;
    }

    /**
     * Tire si l'arme est prête et relance le temps de recharge
     * @param depart le point de départ des balles, en coordonnées monde
     * @param angleVise l'angle visé en radians (0 = vers la droite, sens horaire car y descend)
     * @return les balles tirées, ou une liste vide si l'arme recharge encore
     */
    public List<Balle> tirer(Vector2D depart, double angleVise) {
        if (!peutTirer()) {
            return List.of();
        }
        recharge = delaiTir;
        List<Double> angles = anglesDesBalles(angleVise);
        List<Balle> balles = new ArrayList<>(angles.size());
        for (double angle : angles) {
            balles.add(creerBalle(depart, angle));
        }
        return balles;
    }

    /**
     * Fabrique une balle de l'arme. Les armes aux balles spéciales redéfinissent cette méthode.
     * @param depart le point de départ, en coordonnées monde
     * @param angle la direction de la balle en radians
     * @return une balle ordinaire portant les dégâts, la portée et l'effet de l'arme
     */
    protected Balle creerBalle(Vector2D depart, double angle) {
        return new Balle(depart, angle, getDegats(), portee, effet);
    }

    /**
     * Calcule la direction de chaque balle d'un tir
     * @param angleVise l'angle visé en radians
     * @return l'angle de chaque balle, une entrée par balle
     */
    protected abstract List<Double> anglesDesBalles(double angleVise);

    /**
     * Dessine l'arme tenue en main, sur un carré de TAILLE pixels,
     * retournée horizontalement si elle vise vers la gauche
     * @param g2 le contexte graphique 2D
     * @param x abscisse monde du coin haut-gauche
     * @param y ordonnée monde du coin haut-gauche
     * @param versGauche true pour dessiner l'arme tournée vers la gauche
     */
    public void render(Graphics2D g2, int x, int y, boolean versGauche) {
        g2.drawImage(versGauche ? imageMiroir : image, x, y, null);
    }
}
