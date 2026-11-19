package entity;

import input.KeyHandler;
import inventaire.Bouclier;
import inventaire.Inventaire;
import main.GamePanel;
import math.Vector2D;
import ui.AnimationSoin;
import weapon.Effet;
import weapon.RecklessHubert;
import weapon.Weapon;
import world.CollisionChecker;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * Joueur contrôlé au clavier
 */
public class Player extends Entity {
    private final AnimationMarche animation = new AnimationMarche("ferrailleur");
    private Direction direction = Direction.HAUT;
    private final KeyHandler keyHandler;
    private CollisionChecker collisionChecker;
    // Armes (portées et dans le sac) et bouclier : l'arme tenue est l'arme principale de l'inventaire.
    // Le joueur ne commence qu'avec le Reckless Hubert, les autres sortent des coffres.
    private final Inventaire inventaire = new Inventaire();
    // Niveau, expérience et niveaux OP : font croître les PV maximum
    private static final int DEGATS_MELEE_BASE = 1;
    private final Progression progression;
    // Niveau réel connu lors de la dernière mise à jour, pour détecter une montée de niveau
    private int niveauConnu;
    // Angle de visée en radians (0 = vers la droite), fixé par le monde selon la souris
    private double angleVisee = 0;

    // Bouclier : absorbe les dégâts avant les PV, puis se recharge après un moment sans être touché.
    // Sa capacité est celle du bouclier porté dans l'inventaire (0 sans bouclier).
    private static final int DELAI_AVANT_RECHARGE = 180; // 3 s sans dégâts
    private static final int FRAMES_PAR_POINT_RECHARGE = 12; // 5 points de bouclier par seconde
    private int pvBouclierMax;
    private int pvBouclier;
    // Frames restantes avant que le bouclier recommence à se recharger
    private int attenteRecharge = 0;
    private int compteurRecharge = 0;

    // Explosion du bouclier mythique : prête au départ, puis 30 s d'attente entre deux explosions
    public static final int RECHARGE_EXPLOSION = 30 * 60;
    private int attenteExplosion = 0;

    // Effet Guérison : un PV rendu toutes les FRAMES_PAR_PV_GUERISON images tant que l'arme est en main
    private static final int FRAMES_PAR_PV_GUERISON = 120;
    private int compteurGuerison = 0;
    // Croix vertes affichées quand une arme soigne le joueur
    private final AnimationSoin animationSoin = new AnimationSoin();

    // Soin progressif (bière) : PV encore à rendre, un toutes les framesParPvSoin images
    private int soinRestant = 0;
    private int framesParPvSoin = 1;
    private int compteurSoin = 0;

    /**
     * Le joueur commence niveau 1, avec seulement un Reckless Hubert commun et sans bouclier
     * @param pvMax les PV maximum au niveau 1, qui croissent ensuite avec le niveau effectif
     */
    public Player(Vector2D position, Vector2D velocity, double speed, int pvMax, KeyHandler keyHandler, CollisionChecker collisionChecker) {
        super(position, velocity, speed, pvMax);
        this.progression = new Progression(pvMax, DEGATS_MELEE_BASE);
        this.niveauConnu = this.progression.getNiveau();
        this.progression.setEcouteurNiveauEffectif(this::appliquerNiveauEffectif);
        this.keyHandler = keyHandler;
        this.collisionChecker = collisionChecker;
        this.inventaire.ajouterArme(new RecklessHubert());
        this.inventaire.setEcouteurBouclier(this::changerBouclier);
    }

    /**
     * Applique le bouclier porté dans l'inventaire : sa capacité devient le maximum de points de bouclier.
     * Les points actuels sont gardés, sans dépasser la nouvelle capacité : changer de bouclier ne le recharge pas.
     * @param bouclier le nouveau bouclier porté, ou null s'il n'y en a plus
     */
    private void changerBouclier(Bouclier bouclier) {
        pvBouclierMax = bouclier == null ? 0 : bouclier.getCapacite();
        pvBouclier = Math.min(pvBouclier, pvBouclierMax);
    }

    /**
     * Getter de la progression du joueur (niveau, expérience, niveaux OP, pénalité d'écart de niveau)
     * @return la progression
     */
    public Progression getProgression() {
        return progression;
    }

    /**
     * Niveau du joueur pour le combat : son niveau effectif (niveau + OP)
     * @return le niveau effectif
     */
    @Override
    public int getNiveau() {
        return progression.getNiveauEffectif();
    }

    /**
     * Reçoit de l'expérience (ex. un ennemi tué) : la progression gère les montées de niveau
     * @param quantite l'expérience gagnée (positive ou nulle)
     */
    public void gagnerExperience(long quantite) {
        progression.ajouterExperience(quantite);
    }

    /**
     * Recalcule les PV maximum quand le niveau effectif change. Comme dans Borderlands 2, une montée de niveau
     * remet les PV au maximum ; un changement de niveau OP les plafonne seulement au nouveau maximum.
     */
    private void appliquerNiveauEffectif() {
        boolean monteeDeNiveau = progression.getNiveau() > niveauConnu;
        niveauConnu = progression.getNiveau();
        definirPvMax(progression.getPvMax(), monteeDeNiveau);
    }

    /**
     * Getter de l'inventaire du joueur
     * @return l'inventaire, dont l'arme principale est l'arme tenue
     */
    public Inventaire getInventaire() {
        return inventaire;
    }

    /**
     * Installe le joueur sur une nouvelle carte : il garde ses PV, son bouclier et ses armes
     * @param collisionChecker le vérificateur de collisions de la nouvelle carte
     * @param x abscisse monde du point d'apparition
     * @param y ordonnée monde du point d'apparition
     */
    public void arriverSurCarte(CollisionChecker collisionChecker, double x, double y) {
        this.collisionChecker = collisionChecker;
        getPosition().setVector2D(x, y);
        getVelocity().setVector2D(0, 0);
    }

    /**
     * Getter des points de bouclier actuels
     * @return les points de bouclier, entre 0 et pvBouclierMax
     */
    public int getPvBouclier() {
        return pvBouclier;
    }

    /**
     * Getter des points de bouclier maximum
     * @return les points de bouclier maximum
     */
    public int getPvBouclierMax() {
        return pvBouclierMax;
    }

    /**
     * Retire les dégâts d'abord au bouclier, puis le surplus aux PV du joueur.
     * Tout dégât interrompt la recharge du bouclier et relance son délai.
     * @param degats le nombre de points retirés (ignoré s'il est négatif ou nul)
     */
    @Override
    public void subirDegats(int degats) {
        if (degats <= 0) {
            return;
        }
        int absorbe = Math.min(pvBouclier, degats);
        pvBouclier -= absorbe;
        super.subirDegats(degats - absorbe);
        attenteRecharge = DELAI_AVANT_RECHARGE;
        compteurRecharge = 0;
    }

    /**
     * Recharge le bouclier d'un point toutes les FRAMES_PAR_POINT_RECHARGE frames,
     * une fois le délai sans dégâts écoulé
     */
    private void rechargerBouclier() {
        if (attenteRecharge > 0) {
            attenteRecharge--;
            return;
        }
        if (pvBouclier >= pvBouclierMax) {
            return;
        }
        if (++compteurRecharge >= FRAMES_PAR_POINT_RECHARGE) {
            compteurRecharge = 0;
            pvBouclier++;
        }
    }

    /**
     * Consomme l'explosion du bouclier si elle est disponible, et relance sa recharge de 30 s
     * @return true si le joueur, vivant, porte un bouclier mythique dont l'explosion est rechargée
     */
    public boolean declencherExplosion() {
        if (estMort() || attenteExplosion > 0 || !aUneExplosion()) {
            return false;
        }
        attenteExplosion = RECHARGE_EXPLOSION;
        return true;
    }

    /**
     * Indique si le bouclier porté est mythique et peut donc exploser
     * @return true avec un bouclier mythique
     */
    public boolean aUneExplosion() {
        Bouclier bouclier = inventaire.getBouclier();
        return bouclier != null && bouclier.aUneExplosion();
    }

    /**
     * Getter du temps restant avant que l'explosion soit de nouveau disponible
     * @return le nombre d'images restantes, 0 si elle est prête
     */
    public int getAttenteExplosion() {
        return attenteExplosion;
    }

    /**
     * Programme un soin rendu petit à petit. S'ajoute à un éventuel soin progressif déjà en cours,
     * qui prend alors le rythme du nouveau.
     * @param pv le nombre de PV à rendre au total (ignoré s'il est négatif ou nul)
     * @param framesParPv le nombre d'images entre deux PV rendus (au moins 1)
     */
    public void soignerProgressivement(int pv, int framesParPv) {
        if (pv <= 0) {
            return;
        }
        soinRestant += pv;
        framesParPvSoin = Math.max(1, framesParPv);
    }

    /**
     * Rend un PV toutes les framesParPvSoin images tant qu'il reste du soin progressif
     */
    private void appliquerSoinProgressif() {
        if (soinRestant <= 0) {
            return;
        }
        if (++compteurSoin >= framesParPvSoin) {
            compteurSoin = 0;
            soinRestant--;
            soigner(1);
        }
    }

    /**
     * Getter de l'arme tenue par le joueur : l'arme principale choisie dans l'inventaire
     * @return l'arme équipée, ou null si aucune arme n'est portée
     */
    public Weapon getArme() {
        return inventaire.getArmeCourante();
    }

    /**
     * Indique si ramasser une arme apporte quelque chose (voir Inventaire.veutArme)
     * @param arme l'arme au sol
     * @return true si l'inventaire la prendrait
     */
    public boolean veutArme(Weapon arme) {
        return inventaire.veutArme(arme);
    }

    /**
     * Range une arme ramassée dans l'inventaire (voir Inventaire.ajouterArme)
     * @param arme l'arme ramassée
     * @return true si l'arme a été rangée
     */
    public boolean ajouterArme(Weapon arme) {
        return inventaire.ajouterArme(arme);
    }

    /**
     * Indique s'il reste une place pour un bouclier ramassé (voir Inventaire.veutBouclier)
     * @return true si l'inventaire le prendrait
     */
    public boolean veutBouclier() {
        return inventaire.veutBouclier();
    }

    /**
     * Range un bouclier ramassé dans l'inventaire (voir Inventaire.ajouterBouclier)
     * @param bouclier le bouclier ramassé
     * @return true si le bouclier a été rangé
     */
    public boolean ajouterBouclier(Bouclier bouclier) {
        return inventaire.ajouterBouclier(bouclier);
    }

    /**
     * Soin apporté par une arme (effets Soin et Guérison) : rend des PV et lance l'animation de croix vertes
     * @param pv les PV rendus
     */
    public void soignerParArme(int pv) {
        if (estMort() || getPv() >= getPvMax()) {
            return;
        }
        soigner(pv);
        animationSoin.declencher();
    }

    /**
     * Régénère un PV toutes les FRAMES_PAR_PV_GUERISON images si l'arme en main a l'effet Guérison
     */
    private void appliquerGuerison() {
        Weapon arme = getArme();
        if (arme == null || !arme.aEffet(Effet.GUERISON) || getPv() >= getPvMax()) {
            compteurGuerison = 0;
            return;
        }
        if (++compteurGuerison >= FRAMES_PAR_PV_GUERISON) {
            compteurGuerison = 0;
            soignerParArme(1);
        }
    }

    /**
     * Passe à une autre arme portée de l'inventaire, en boucle
     * @param decalage le nombre de crans (positif : arme suivante, négatif : arme précédente)
     */
    public void changerArme(int decalage) {
        inventaire.changerArme(decalage);
    }

    /**
     * Enregistre l'objet à prévenir chaque fois que l'arme tenue change
     * (molette, ramassage, choix ou déplacement dans la fenêtre d'inventaire)
     * @param ecouteur reçoit la nouvelle arme tenue (null si aucune arme n'est portée)
     */
    public void setEcouteurArme(Consumer<Weapon> ecouteur) {
        inventaire.setEcouteurArme(ecouteur);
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
        // Toutes les armes portées rechargent, même celles qui ne sont pas en main
        for (Weapon arme : inventaire.getArmesPortees()) {
            arme.update();
        }
        if (attenteExplosion > 0) {
            attenteExplosion--;
        }
        if (!estMort()) {
            rechargerBouclier();
            appliquerSoinProgressif();
            appliquerGuerison();
        }
        animationSoin.update();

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
        animationSoin.render(g2d, screenX, screenY);
    }

    /**
     * Dessine l'arme au niveau de la main, tournée du côté où vise le joueur (rien sans arme portée)
     * @param g2d le contexte graphique 2D
     * @param screenX abscisse du sprite du joueur
     * @param screenY ordonnée du sprite du joueur
     */
    private void renderArme(Graphics2D g2d, int screenX, int screenY) {
        int p = GamePanel.TILE_SIZE / 16; // taille d'un pixel d'art du joueur
        Weapon arme = getArme();
        if (arme == null) {
            return;
        }
        boolean versGauche = Math.cos(angleVisee) < 0;
        // Positions choisies pour que la crosse tombe dans la main (vers le pixel d'art (9, 11))
        int armeX = screenX + (versGauche ? GamePanel.TILE_SIZE - 8 * p - Weapon.TAILLE : 8 * p);
        int armeY = screenY + 5 * p;
        arme.render(g2d, armeX, armeY, versGauche);
    }
}
