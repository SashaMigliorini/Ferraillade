package weapon;

import asset.AssetManager;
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
public abstract class Weapon {
    // Une arme en main fait une demi-case, pour rester plus petite que le personnage
    public static final int TAILLE = GamePanel.TILE_SIZE / 2;

    private final String nom;
    private final int degats;
    private final int delaiTir;
    private final double portee;
    private final BufferedImage image;
    // Version retournée, préparée une fois pour ne pas retourner l'image à chaque rendu
    private final BufferedImage imageMiroir;
    // Images restantes avant de pouvoir tirer à nouveau
    private int recharge = 0;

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
        this.image = AssetManager.getImage(cheminImage, TAILLE, TAILLE);
        this.imageMiroir = AssetManager.getImageMiroir(cheminImage, TAILLE, TAILLE);
    }

    /**
     * Getter du nom de l'arme
     * @return le nom
     */
    public String getNom() {
        return nom;
    }

    /**
     * Getter des dégâts infligés par chaque balle
     * @return les PV retirés par balle
     */
    public int getDegats() {
        return degats;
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
            balles.add(new Balle(depart, angle, degats, portee));
        }
        return balles;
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
