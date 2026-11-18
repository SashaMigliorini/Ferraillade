package entity;

import algoparcour.ChampDeDistances;
import algoparcour.ChampDeDistancesBloc;
import graphe.Coordonnees;
import graphe.Graphe;
import graphe.Sommet;
import main.GamePanel;
import math.Vector2D;
import ui.BarreDeVie;
import world.GrilleOccupation;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Araignée géante : le boss de chaque carte. Elle occupe un bloc de 2x2 cases, lente mais très résistante,
 * et frappe fort. Comme les monstres, elle avance case par case en réservant tout son bloc,
 * mais suit son propre champ de distances : elle ne s'engage jamais dans un couloir trop étroit pour elle.
 */
public class AraigneeGeante extends Entity {
    // Côté du bloc occupé, en cases
    public static final int TAILLE_CASES = 2;
    private static final int TAILLE = TAILLE_CASES * GamePanel.TILE_SIZE;
    private static final double VITESSE = 2.0;
    // PV et dégâts au niveau 1, multipliés ensuite par 1,13^(niveau − 1)
    private static final int PV_MAX = 60;
    private static final int DEGATS = 3;
    // Une morsure par seconde
    private static final int DELAI_ATTAQUE = 60;
    // Allonge de l'attaque autour de la hitbox : ses longues pattes portent une demi-case plus loin
    private static final int PORTEE_ATTAQUE = GamePanel.TILE_SIZE / 2;
    // Multiplicateur d'archétype d'un boss : au niveau 1, de quoi passer le niveau 2 à elle seule
    private static final double MULTIPLICATEUR_EXPERIENCE = 6.0;

    // Corps sans le bout des pattes : marge d'un huitième de case autour du sprite
    private final Rectangle hitbox = new Rectangle(
            GamePanel.TILE_SIZE / 4, GamePanel.TILE_SIZE / 4,
            TAILLE - GamePanel.TILE_SIZE / 2, TAILLE - GamePanel.TILE_SIZE / 2
    );
    private final AnimationMarche animation = new AnimationMarche("araignee", TAILLE);
    private final Graphe graphe;
    // Champ des monstres : sa source est la case du joueur, déjà mise à jour par le monde
    private final ChampDeDistances champJoueur;
    private final ChampDeDistancesBloc champ;
    private final GrilleOccupation occupation;
    private final Player player;
    private Direction direction = Direction.BAS;
    // Case haut-gauche du bloc où l'araignée est posée
    private Sommet ancre;
    // Case haut-gauche du prochain bloc à atteindre, null quand elle est posée
    private Sommet cible;
    private int recharge = 0;
    private final int niveau;
    private final int degats;

    /**
     * @param niveau le niveau de l'araignée (au moins 1) : PV et dégâts × 1,13^(niveau − 1)
     * @param ancre la case haut-gauche du bloc de départ, dont les cases doivent être libres
     * @param graphe le graphe de la carte
     * @param champJoueur le champ de distances des monstres, dont la source est la case du joueur
     * @param champ le champ de distances des blocs de TAILLE_CASES cases
     * @param occupation la grille des cases réservées, partagée avec les monstres
     * @param player le joueur à attaquer
     */
    public AraigneeGeante(int niveau, Sommet ancre, Graphe graphe, ChampDeDistances champJoueur,
                          ChampDeDistancesBloc champ, GrilleOccupation occupation, Player player) {
        super(new Vector2D(ancre.getCoordonnees().colonne() * GamePanel.TILE_SIZE,
                        ancre.getCoordonnees().ligne() * GamePanel.TILE_SIZE),
                new Vector2D(0, 0), VITESSE, Progression.statistiqueAuNiveau(PV_MAX, Math.max(1, niveau)));
        this.niveau = Math.max(1, niveau);
        this.degats = Progression.statistiqueAuNiveau(DEGATS, this.niveau);
        this.ancre = ancre;
        this.graphe = graphe;
        this.champJoueur = champJoueur;
        this.champ = champ;
        this.occupation = occupation;
        this.player = player;
        occuperBloc(ancre);
    }

    @Override
    public Rectangle getHitbox() {
        return hitbox;
    }

    @Override
    public int getTailleSprite() {
        return TAILLE;
    }

    @Override
    public int getNiveau() {
        return niveau;
    }

    /**
     * Expérience rapportée avant pénalité d'écart : xpBase × archétype du boss × niveau^1,8
     * @return l'expérience donnée
     */
    @Override
    public long getExperienceDonnee() {
        return Progression.experienceEnnemi(MULTIPLICATEUR_EXPERIENCE, niveau);
    }

    /**
     * Attaque si le joueur est à portée, puis avance d'un bloc vers lui
     */
    @Override
    public void update() {
        attaquer();
        champ.calculer(champJoueur.getSource());

        if (cible == null) {
            cible = choisirCible();
            if (cible == null) {
                return;
            }
            occuperBloc(cible);
        }

        double cibleX = cible.getCoordonnees().colonne() * GamePanel.TILE_SIZE;
        double cibleY = cible.getCoordonnees().ligne() * GamePanel.TILE_SIZE;
        double dx = cibleX - getPosition().getX();
        double dy = cibleY - getPosition().getY();
        direction = Direction.depuis(dx, dy, direction);

        if (Math.abs(dx) + Math.abs(dy) <= getSpeed()) {
            getPosition().setVector2D(cibleX, cibleY);
            // Les deux blocs se chevauchent : on libère l'ancien puis on reprend tout le nouveau
            libererBloc(ancre);
            ancre = cible;
            cible = null;
            occuperBloc(ancre);
        } else {
            getVelocity().setVector2D(dx, dy);
            move();
        }
        animation.avancer();
    }

    /**
     * Choisit au hasard un bloc voisin (décalé d'une case) libre et plus proche du joueur
     * @return l'ancre du bloc suivant, ou null si l'araignée touche le joueur, est bloquée ou sans chemin
     */
    private Sommet choisirCible() {
        Coordonnees a = ancre.getCoordonnees();
        int distanceActuelle = champ.distance(a.ligne(), a.colonne());
        if (distanceActuelle == 0 || distanceActuelle == ChampDeDistancesBloc.INACCESSIBLE) {
            return null;
        }
        Sommet choisi = null;
        int candidats = 0;
        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : directions) {
            int l = a.ligne() + d[0];
            int c = a.colonne() + d[1];
            if (champ.distance(l, c) < distanceActuelle && blocLibre(l, c)) {
                candidats++;
                if (ThreadLocalRandom.current().nextInt(candidats) == 0) {
                    choisi = graphe.GetSommet(l, c);
                }
            }
        }
        return choisi;
    }

    /**
     * Indique si aucune autre entité ne tient une case du bloc ancré en (ligne, colonne)
     */
    private boolean blocLibre(int ligne, int colonne) {
        for (int dl = 0; dl < TAILLE_CASES; dl++) {
            for (int dc = 0; dc < TAILLE_CASES; dc++) {
                if (!occupation.estLibre(graphe.GetSommet(ligne + dl, colonne + dc), this)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Réserve toutes les cases du bloc ancré sur une case
     */
    private void occuperBloc(Sommet ancreBloc) {
        Coordonnees a = ancreBloc.getCoordonnees();
        for (int dl = 0; dl < TAILLE_CASES; dl++) {
            for (int dc = 0; dc < TAILLE_CASES; dc++) {
                occupation.occuper(graphe.GetSommet(a.ligne() + dl, a.colonne() + dc), this);
            }
        }
    }

    /**
     * Libère les cases du bloc ancré sur une case (ignoré si null)
     */
    private void libererBloc(Sommet ancreBloc) {
        if (ancreBloc == null) {
            return;
        }
        Coordonnees a = ancreBloc.getCoordonnees();
        for (int dl = 0; dl < TAILLE_CASES; dl++) {
            for (int dc = 0; dc < TAILLE_CASES; dc++) {
                occupation.liberer(graphe.GetSommet(a.ligne() + dl, a.colonne() + dc), this);
            }
        }
    }

    /**
     * Libère les cases tenues par l'araignée quand elle est tuée
     */
    @Override
    public void retirerDuMonde() {
        libererBloc(ancre);
        libererBloc(cible);
    }

    /**
     * Mord le joueur s'il est à portée, au plus une fois toutes les DELAI_ATTAQUE images
     */
    private void attaquer() {
        if (recharge > 0) {
            recharge--;
            return;
        }
        if (player.estMort() || !joueurAPortee()) {
            return;
        }
        player.subirDegats(degats);
        recharge = DELAI_ATTAQUE;
    }

    /**
     * Indique si la hitbox du joueur touche celle de l'araignée agrandie de PORTEE_ATTAQUE
     * @return true si le joueur est à portée
     */
    private boolean joueurAPortee() {
        Rectangle lui = player.getHitbox();
        double mx = getPosition().getX() + hitbox.x - PORTEE_ATTAQUE;
        double my = getPosition().getY() + hitbox.y - PORTEE_ATTAQUE;
        double mLargeur = hitbox.width + 2.0 * PORTEE_ATTAQUE;
        double mHauteur = hitbox.height + 2.0 * PORTEE_ATTAQUE;
        double lx = player.getPosition().getX() + lui.x;
        double ly = player.getPosition().getY() + lui.y;
        return mx < lx + lui.width && lx < mx + mLargeur && my < ly + lui.height && ly < my + mHauteur;
    }

    @Override
    public void render(Graphics2D g2) {
        int x = (int) Math.round(getPosition().getX());
        int y = (int) Math.round(getPosition().getY());
        g2.drawImage(animation.image(direction), x, y, null);
        // Barre de vie large comme le corps, au-dessus du sprite
        int p = GamePanel.SCALE;
        BarreDeVie.dessiner(g2, x + hitbox.x, y - 4 * p, hitbox.width, 6 * p, getPv(), getPvMax());
    }
}
