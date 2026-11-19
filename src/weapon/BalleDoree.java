package weapon;

import entity.Entity;
import main.GamePanel;
import math.Vector2D;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Balle dorée du Smug Leopold : plus rapide qu'une balle ordinaire, elle vire vers le monstre le plus proche,
 * traverse les murs, blesse chaque monstre de sa trajectoire une seule fois sans s'arrêter
 * et applique tous les effets à chaque impact.
 */
public class BalleDoree extends Balle {
    private static final Color TRAINEE = new Color(0xff, 0x8c, 0x1a, 0xa0);
    private static final Color CONTOUR = new Color(0xf4, 0xc4, 0x40);
    private static final Color COEUR = new Color(0x5a, 0xf0, 0xff);
    private static final double VITESSE = 16;
    // Angle maximum dont la balle peut tourner à chaque image
    private static final double VIRAGE_MAX = Math.toRadians(9);
    // Distance au-delà de laquelle la balle ne repère plus les monstres
    private static final double PORTEE_GUIDAGE = 8 * GamePanel.TILE_SIZE;
    private static final List<Effet> TOUS_LES_EFFETS = List.of(Effet.values());

    // Monstres déjà blessés par cette balle, comparés par identité
    private final Set<Entity> touchees = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * @param depart le point de départ, en coordonnées monde (copié)
     * @param angle la direction de départ en radians
     * @param degats les PV retirés à chaque monstre touché
     * @param portee la distance en pixels avant que la balle ne disparaisse
     */
    public BalleDoree(Vector2D depart, double angle, int degats, double portee) {
        super(depart, angle, degats, portee, null, VITESSE);
    }

    /**
     * Tourne d'au plus VIRAGE_MAX vers le monstre vivant le plus proche, pas encore touché, à moins de PORTEE_GUIDAGE
     * @param entites les entités du monde
     * @param joueur le joueur, jamais visé
     */
    @Override
    public void guider(List<Entity> entites, Entity joueur) {
        double x = getPosition().getX();
        double y = getPosition().getY();
        Entity proie = null;
        double meilleure = PORTEE_GUIDAGE * PORTEE_GUIDAGE;
        for (Entity entity : entites) {
            if (entity == joueur || entity.estMort() || touchees.contains(entity)) {
                continue;
            }
            double dx = centreX(entity) - x;
            double dy = centreY(entity) - y;
            double distance = dx * dx + dy * dy;
            if (distance < meilleure) {
                meilleure = distance;
                proie = entity;
            }
        }
        if (proie == null) {
            return;
        }
        double voulu = Math.atan2(centreY(proie) - y, centreX(proie) - x);
        // Écart ramené dans [-π, π] pour tourner du côté le plus court
        double ecart = Math.atan2(Math.sin(voulu - getAngle()), Math.cos(voulu - getAngle()));
        orienter(getAngle() + Math.clamp(ecart, -VIRAGE_MAX, VIRAGE_MAX));
    }

    @Override
    public boolean traverseMurs() {
        return true;
    }

    @Override
    public boolean peutToucher(Entity entity) {
        return !touchees.contains(entity);
    }

    /**
     * Retient le monstre touché et continue sa course
     * @param entity l'entité touchée
     */
    @Override
    public void apresImpact(Entity entity) {
        touchees.add(entity);
    }

    @Override
    public List<Effet> getEffets() {
        return TOUS_LES_EFFETS;
    }

    /**
     * Dessine une traînée orange derrière un losange doré à cœur cyan
     * @param g2 le contexte graphique 2D, en coordonnées monde
     */
    @Override
    public void render(Graphics2D g2) {
        int p = GamePanel.SCALE;
        double x = getPosition().getX();
        double y = getPosition().getY();
        double angle = getAngle();
        Stroke ancien = g2.getStroke();
        g2.setStroke(new BasicStroke(3 * p, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(TRAINEE);
        g2.drawLine((int) Math.round(x), (int) Math.round(y),
                (int) Math.round(x - Math.cos(angle) * 2 * VITESSE), (int) Math.round(y - Math.sin(angle) * 2 * VITESSE));
        g2.setStroke(ancien);
        int cx = (int) Math.round(x);
        int cy = (int) Math.round(y);
        int r = 4 * p;
        g2.setColor(CONTOUR);
        g2.fillPolygon(new int[]{cx - r, cx, cx + r, cx}, new int[]{cy, cy - r, cy, cy + r}, 4);
        g2.setColor(COEUR);
        g2.fillRect(cx - p, cy - p, 2 * p, 2 * p);
    }

    /**
     * Abscisse monde du centre du sprite d'une entité
     */
    private static double centreX(Entity entity) {
        return entity.getPosition().getX() + entity.getTailleSprite() / 2.0;
    }

    /**
     * Ordonnée monde du centre du sprite d'une entité
     */
    private static double centreY(Entity entity) {
        return entity.getPosition().getY() + entity.getTailleSprite() / 2.0;
    }
}
