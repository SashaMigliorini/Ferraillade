package entity;

import input.KeyHandler;
import main.GamePanel;
import math.Vector2D;
import weapon.FilthyNorbert;
import weapon.GreasyGustave;
import weapon.RecklessHubert;
import weapon.Weapon;
import world.CollisionChecker;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Joueur contrôlé au clavier
 */
public class Player extends Entity {
    private final AnimationMarche animation = new AnimationMarche("ferrailleur");
    private Direction direction = Direction.HAUT;
    private final KeyHandler keyHandler;
    private final CollisionChecker collisionChecker;
    // Armes portées par le joueur ; il tient le Reckless Hubert au départ
    private final List<Weapon> armes = List.of(new RecklessHubert(), new GreasyGustave(), new FilthyNorbert());
    private int indexArme = 0;
    // Angle de visée en radians (0 = vers la droite), fixé par le monde selon la souris
    private double angleVisee = 0;

    public Player(Vector2D position, Vector2D velocity, double speed, int pvMax, KeyHandler keyHandler, CollisionChecker collisionChecker) {
        super(position, velocity, speed, pvMax);
        this.keyHandler = keyHandler;
        this.collisionChecker = collisionChecker;
    }

    /**
     * Getter de l'arme tenue par le joueur
     * @return l'arme équipée
     */
    public Weapon getArme() {
        return armes.get(indexArme);
    }

    /**
     * Passe à une autre arme de l'inventaire, en boucle
     * @param decalage le nombre de crans (positif : arme suivante, négatif : arme précédente)
     */
    public void changerArme(int decalage) {
        indexArme = Math.floorMod(indexArme + decalage, armes.size());
    }

    /**
     * Renvoie le point d'où partent les balles : le centre de l'arme tenue en main
     * @return un nouveau Vector2D en coordonnées monde
     */
    public Vector2D getPointDeTir() {
        int p = GamePanel.TILE_SIZE / 16;
        return new Vector2D(
                getPosition().getX() + GamePanel.TILE_SIZE / 2.0,
                getPosition().getY() + 5 * p + Weapon.TAILLE / 2.0
        );
    }

    /**
     * Oriente l'arme vers un point du monde
     * @param cibleX abscisse monde visée
     * @param cibleY ordonnée monde visée
     */
    public void viser(double cibleX, double cibleY) {
        Vector2D depart = getPointDeTir();
        angleVisee = Math.atan2(cibleY - depart.getY(), cibleX - depart.getX());
    }

    /**
     * Getter de l'angle de visée
     * @return l'angle en radians (0 = vers la droite, sens horaire car y descend)
     */
    public double getAngleVisee() {
        return angleVisee;
    }

    /**
     * Met à jour le joueur en fonction des touches pressées
     */
    @Override
    public void update() {
        // Toutes les armes rechargent, même celles rangées
        for (Weapon arme : armes) {
            arme.update();
        }

        Vector2D inputDirection = keyHandler.getDirection();
        double dx = inputDirection.getX();
        double dy = inputDirection.getY();

        direction = Direction.depuis(dx, dy, direction);

        getVelocity().setVector2D(0, 0);
        if (dx != 0 || dy != 0) {
            // Glissement : si le déplacement complet est bloqué, on tente chaque axe séparément
            if (tryMove(dx, dy) || tryMove(dx, 0) || tryMove(0, dy)) {
                move();
            }
            animation.avancer();
        }
    }

    /**
     * Fixe la vélocité sur la direction donnée et vérifie que le déplacement est libre
     * @param dx composante horizontale de la direction
     * @param dy composante verticale de la direction
     * @return true si la position projetée ne touche aucune tuile solide
     */
    private boolean tryMove(double dx, double dy) {
        if (dx == 0 && dy == 0) {
            return false;
        }
        getVelocity().setVector2D(dx, dy);
        return collisionChecker.CheckCollision(this);
    }

    /**
     * Calcule et renvoie la position future théorique (N+1) selon la vélocité actuelle
     * sans modifier la position réelle de l'entité.
     *
     * @return un nouveau Vector2D représentant la coordonnée projetée
     */
    public Vector2D getNextPosition() {
        Vector2D dir = this.getVelocity().getVector2D();
        Vector2D nextPos = this.getPosition().getVector2D();
        if (dir.length() == 0) {
            return nextPos;
        }
        dir.normalize();
        dir.multiply(this.getSpeed());
        nextPos.add(dir);
        return nextPos;
    }

    @Override
    public void render(Graphics2D g2d) {
        int screenX = (int) Math.round(getPosition().getX());
        int screenY = (int) Math.round(getPosition().getY());

        // Image déjà à la taille d'une tuile : copie directe, sans redimensionnement
        BufferedImage currentImage = animation.image(direction);

        // De dos, l'arme passe derrière le corps ; sinon elle est dessinée par-dessus
        boolean armeDerriere = direction == Direction.HAUT;
        if (armeDerriere) {
            renderArme(g2d, screenX, screenY);
        }
        if (currentImage != null) {
            g2d.drawImage(currentImage, screenX, screenY, null);
        }
        if (!armeDerriere) {
            renderArme(g2d, screenX, screenY);
        }
    }

    /**
     * Dessine l'arme au niveau de la main, tournée du côté où vise le joueur
     * @param g2d le contexte graphique 2D
     * @param screenX abscisse du sprite du joueur
     * @param screenY ordonnée du sprite du joueur
     */
    private void renderArme(Graphics2D g2d, int screenX, int screenY) {
        int p = GamePanel.TILE_SIZE / 16; // taille d'un pixel d'art du joueur
        boolean versGauche = Math.cos(angleVisee) < 0;
        // Positions choisies pour que la crosse tombe dans la main (vers le pixel d'art (9, 11))
        int armeX = screenX + (versGauche ? GamePanel.TILE_SIZE - 8 * p - Weapon.TAILLE : 8 * p);
        int armeY = screenY + 5 * p;
        getArme().render(g2d, armeX, armeY, versGauche);
    }
}
