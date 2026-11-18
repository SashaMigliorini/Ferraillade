package weapon;

import main.GamePanel;
import math.Vector2D;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Balle tirée par une arme : avance en ligne droite jusqu'à toucher quelque chose ou atteindre sa portée
 */
public class Balle {
    private static final Color CONTOUR = new Color(0xe0, 0x7a, 0x1f);
    private static final Color COEUR = new Color(0xff, 0xe6, 0x9a);
    // Pixels parcourus à chaque image
    private static final double VITESSE = 12;
    // Côté du carré dessiné, en pixels écran
    private static final int TAILLE = 4 * GamePanel.SCALE;

    private final Vector2D position;
    private final Vector2D deplacement;
    private final int degats;
    private final double portee;
    // Effet de l'arme qui l'a tirée, null s'il n'y en a pas
    private final Effet effet;
    private double distanceParcourue = 0;
    private boolean active = true;

    /**
     * @param depart le point de départ, en coordonnées monde (copié)
     * @param angle la direction en radians (0 = vers la droite)
     * @param degats les PV retirés à l'entité touchée
     * @param portee la distance en pixels avant que la balle ne disparaisse
     * @param effet l'effet de l'arme, appliqué à l'impact (null accepté)
     */
    public Balle(Vector2D depart, double angle, int degats, double portee, Effet effet) {
        this.position = depart.getVector2D();
        this.deplacement = new Vector2D(Math.cos(angle) * VITESSE, Math.sin(angle) * VITESSE);
        this.degats = degats;
        this.portee = portee;
        this.effet = effet;
    }

    /**
     * Fait avancer la balle et la désactive une fois sa portée atteinte
     */
    public void update() {
        position.add(deplacement);
        distanceParcourue += VITESSE;
        if (distanceParcourue >= portee) {
            active = false;
        }
    }

    /**
     * Getter de la position du centre de la balle
     * @return la position en coordonnées monde
     */
    public Vector2D getPosition() {
        return position;
    }

    /**
     * Getter des dégâts de la balle
     * @return les PV retirés à l'entité touchée
     */
    public int getDegats() {
        return degats;
    }

    /**
     * Indique si la balle est encore en vol
     * @return false une fois qu'elle a touché quelque chose ou dépassé sa portée
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Arrête la balle, après un impact
     */
    public void desactiver() {
        active = false;
    }

    /**
     * Getter de l'effet de la balle
     * @return l'effet de l'arme qui l'a tirée, ou null
     */
    public Effet getEffet() {
        return effet;
    }

    /**
     * Dessine la balle : un petit carré clair bordé d'orange (ou aux couleurs de son effet), centré sur sa position
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        int p = GamePanel.SCALE;
        int x = (int) Math.round(position.getX()) - TAILLE / 2;
        int y = (int) Math.round(position.getY()) - TAILLE / 2;
        g2.setColor(effet == null ? CONTOUR : effet.getContourBalle());
        g2.fillRect(x, y, TAILLE, TAILLE);
        g2.setColor(effet == null ? COEUR : effet.getCoeurBalle());
        g2.fillRect(x + p, y + p, TAILLE - 2 * p, TAILLE - 2 * p);
    }
}
