package entity;

import algoparcour.ChampDeDistances;
import graphe.Sommet;
import main.GamePanel;
import math.Vector2D;
import ui.BarreDeVie;
import world.GrilleOccupation;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Monstre ennemi du joueur, dont l'apparence et les caractéristiques viennent de son TypeMonstre.
 * Il se déplace case par case en descendant le champ de distances vers le joueur,
 * en réservant chaque case pour ne jamais se superposer à un autre monstre.
 */
public class Monstre extends Entity {
    // Allonge de l'attaque autour de la hitbox : un monstre sur une case voisine du joueur peut le frapper
    private static final int PORTEE_ATTAQUE = GamePanel.TILE_SIZE / 3;

    private final TypeMonstre type;
    // Niveau fixé à l'apparition : PV, dégâts et expérience en découlent
    private final int niveau;
    private final int degats;
    private final AnimationMarche animation;
    private final ChampDeDistances champ;
    private final GrilleOccupation occupation;
    private final Player player;
    private Direction direction = Direction.BAS;
    // Case où le monstre est posé (ou qu'il vient de quitter pendant un déplacement)
    private Sommet caseActuelle;
    // Prochaine case à atteindre, null quand le monstre est posé sur une case
    private Sommet cible;
    // Frames restantes avant de pouvoir attaquer à nouveau
    private int recharge = 0;

    /**
     * @param type l'espèce du monstre (sprites, vitesse, PV, dégâts)
     * @param niveau le niveau du monstre (au moins 1) : PV et dégâts × 1,13^(niveau − 1)
     * @param depart la case de départ, qui doit être libre dans la grille d'occupation
     * @param champ le champ de distances vers le joueur, partagé par tous les monstres
     * @param occupation la grille des cases réservées, partagée par tous les monstres
     * @param player le joueur à attaquer
     */
    public Monstre(TypeMonstre type, int niveau, Sommet depart, ChampDeDistances champ, GrilleOccupation occupation,
                   Player player) {
        super(new Vector2D(depart.getCoordonnees().colonne() * GamePanel.TILE_SIZE,
                        depart.getCoordonnees().ligne() * GamePanel.TILE_SIZE),
                new Vector2D(0, 0), type.getVitesse(),
                Progression.statistiqueAuNiveau(type.getPvMax(), Math.max(1, niveau)));
        this.type = type;
        this.niveau = Math.max(1, niveau);
        this.degats = Progression.statistiqueAuNiveau(type.getDegats(), this.niveau);
        this.animation = new AnimationMarche(type.getSprites());
        this.champ = champ;
        this.occupation = occupation;
        this.player = player;
        this.caseActuelle = depart;
        occupation.occuper(depart, this);
    }

    /**
     * Getter de l'espèce du monstre
     * @return le TypeMonstre
     */
    public TypeMonstre getType() {
        return type;
    }

    @Override
    public int getNiveau() {
        return niveau;
    }

    /**
     * Expérience rapportée au joueur avant pénalité d'écart : xpBase × archétype de l'espèce × niveau^1,8
     * @return l'expérience donnée
     */
    @Override
    public long getExperienceDonnee() {
        return Progression.experienceEnnemi(type.getMultiplicateurExperience(), niveau);
    }

    /**
     * Déplace le monstre case par case vers le joueur, en suivant le champ de distances
     */
    @Override
    public void update() {
        attaquer();

        // La cible n'est choisie qu'une fois la case précédente atteinte : le monstre reste aligné sur la grille
        if (cible == null) {
            cible = choisirCible();
            if (cible == null) {
                return;
            }
            occupation.occuper(cible, this);
        }

        double cibleX = cible.getCoordonnees().colonne() * GamePanel.TILE_SIZE;
        double cibleY = cible.getCoordonnees().ligne() * GamePanel.TILE_SIZE;
        double dx = cibleX - getPosition().getX();
        double dy = cibleY - getPosition().getY();
        direction = Direction.depuis(dx, dy, direction);

        // Dernier pas plus court que la vitesse : on se pose exactement sur la case et on libère l'ancienne
        if (Math.abs(dx) + Math.abs(dy) <= getSpeed()) {
            getPosition().setVector2D(cibleX, cibleY);
            occupation.liberer(caseActuelle, this);
            caseActuelle = cible;
            cible = null;
        } else {
            getVelocity().setVector2D(dx, dy);
            move();
        }
        animation.avancer();
    }

    /**
     * Choisit au hasard une case voisine libre plus proche du joueur.
     * Le hasard départage les voisins à égalité : les monstres se répartissent autour du joueur
     * au lieu de tous suivre la même file.
     * @return la case suivante, ou null si le monstre est arrivé, bloqué ou sans chemin
     */
    private Sommet choisirCible() {
        int distanceActuelle = champ.distance(caseActuelle);
        if (distanceActuelle == 0 || distanceActuelle == ChampDeDistances.INACCESSIBLE) {
            return null;
        }
        Sommet choisi = null;
        int candidats = 0;
        for (Sommet voisin : caseActuelle.getVoisins()) {
            if (champ.distance(voisin) < distanceActuelle && occupation.estLibre(voisin, this)) {
                candidats++;
                // Tirage uniforme parmi les candidats sans créer de liste (échantillonnage par réservoir)
                if (ThreadLocalRandom.current().nextInt(candidats) == 0) {
                    choisi = voisin;
                }
            }
        }
        return choisi;
    }

    /**
     * Libère les cases tenues par le monstre quand il est retiré du monde
     */
    @Override
    public void retirerDuMonde() {
        occupation.liberer(caseActuelle, this);
        occupation.liberer(cible, this);
    }

    /**
     * Retire au joueur les dégâts du monstre (selon son niveau) s'il est à portée,
     * au plus une fois toutes les delaiAttaque frames de son type
     */
    public void attaquer() {
        if (recharge > 0) {
            recharge--;
            return;
        }
        if (player.estMort() || !joueurAPortee()) {
            return;
        }
        player.subirDegats(degats);
        recharge = type.getDelaiAttaque();
    }

    /**
     * Indique si la hitbox du joueur touche celle du monstre agrandie de PORTEE_ATTAQUE, en coordonnées monde
     * @return true si le joueur est à portée
     */
    private boolean joueurAPortee() {
        Rectangle moi = getHitbox();
        Rectangle lui = player.getHitbox();
        double mx = getPosition().getX() + moi.x - PORTEE_ATTAQUE;
        double my = getPosition().getY() + moi.y - PORTEE_ATTAQUE;
        double mLargeur = moi.width + 2.0 * PORTEE_ATTAQUE;
        double mHauteur = moi.height + 2.0 * PORTEE_ATTAQUE;
        double lx = player.getPosition().getX() + lui.x;
        double ly = player.getPosition().getY() + lui.y;
        return mx < lx + lui.width && lx < mx + mLargeur && my < ly + lui.height && ly < my + mHauteur;
    }

    @Override
    public void render(Graphics2D g2d) {
        int screenX = (int) Math.round(getPosition().getX());
        int screenY = (int) Math.round(getPosition().getY());

        // Image déjà à la taille d'une tuile : copie directe, sans redimensionnement
        g2d.drawImage(animation.image(direction), screenX, screenY, null);

        // Petite barre au-dessus de la tête, aussi large que la hitbox
        int p = GamePanel.SCALE;
        BarreDeVie.dessiner(g2d, screenX + getHitbox().x, screenY - 4 * p, getHitbox().width, 5 * p, getPv(), getPvMax());
    }
}
