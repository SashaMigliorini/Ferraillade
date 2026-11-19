package weapon;

import entity.Entity;
import main.GamePanel;
import math.Vector2D;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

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
    private final double vitesse;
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
        this(depart, angle, degats, portee, effet, VITESSE);
    }

    /**
     * Constructeur des balles spéciales, qui choisissent leur vitesse
     * @param depart le point de départ, en coordonnées monde (copié)
     * @param angle la direction en radians (0 = vers la droite)
     * @param degats les PV retirés à l'entité touchée
     * @param portee la distance en pixels avant que la balle ne disparaisse
     * @param effet l'effet de l'arme, appliqué à l'impact (null accepté)
     * @param vitesse les pixels parcourus à chaque image
     */
    protected Balle(Vector2D depart, double angle, int degats, double portee, Effet effet, double vitesse) {
        this.position = depart.getVector2D();
        this.vitesse = vitesse;
        this.deplacement = new Vector2D(0, 0);
        this.degats = degats;
        this.portee = portee;
        this.effet = effet;
        orienter(angle);
    }

    /**
     * Change la direction de la balle sans changer sa vitesse
     * @param angle la nouvelle direction en radians
     */
    protected void orienter(double angle) {
        deplacement.setVector2D(Math.cos(angle) * vitesse, Math.sin(angle) * vitesse);
    }

    /**
     * Getter de la direction actuelle de la balle
     * @return l'angle en radians (0 = vers la droite)
     */
    public double getAngle() {
        return Math.atan2(deplacement.getY(), deplacement.getX());
    }

    /**
     * Laisse la balle corriger sa trajectoire selon les entités du monde, avant de se déplacer.
     * Une balle ordinaire file tout droit : ne fait rien.
     * @param entites les entités du monde
     * @param joueur le joueur, qui n'est jamais visé
     */
    public void guider(List<Entity> entites, Entity joueur) {
    }

    /**
     * Indique si la balle passe à travers les murs
     * @return false pour une balle ordinaire
     */
    public boolean traverseMurs() {
        return false;
    }

    /**
     * Indique si la balle peut encore blesser cette entité
     * @param entity l'entité sur la trajectoire
     * @return true pour une balle ordinaire, qui s'arrête au premier impact
     */
    public boolean peutToucher(Entity entity) {
        return true;
    }

    /**
     * Prévient la balle qu'elle vient de blesser une entité. Une balle ordinaire s'arrête.
     * @param entity l'entité touchée
     */
    public void apresImpact(Entity entity) {
        desactiver();
    }

    /**
     * Effets appliqués à l'impact
     * @return l'effet de la balle, ou une liste vide si elle n'en a pas
     */
    public List<Effet> getEffets() {
        return effet == null ? List.of() : List.of(effet);
    }

    /**
     * Fait avancer la balle et la désactive une fois sa portée atteinte
     */
    public void update() {
        position.add(deplacement);
        distanceParcourue += vitesse;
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
