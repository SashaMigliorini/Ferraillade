package world;

import algoparcour.ChampDeDistances;
import entity.BossGeant;
import entity.Entity;
import entity.Player;
import entity.Progression;
import entity.TypeBoss;
import entity.TypeMonstre;
import graphe.Graphe;
import graphe.Sommet;
import input.KeyHandler;
import input.MouseHandler;
import main.GamePanel;
import math.Vector2D;
import objet.ArmeAuSol;
import objet.ObjetAuSol;
import tile.TileManager;
import weapon.Balle;
import weapon.Eclair;
import weapon.Effet;
import weapon.SmugLeopold;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Monde du jeu : la carte, les coffres, le joueur et les autres entités
 */
public class World {
    // Nombre de monstres présents au lancement, d'espèces tirées au hasard
    private static final int NB_MONSTRES = 20;
    // Nombre de coffres posés au hasard sur la carte
    private static final int NB_COFFRES = 15;
    // Nombre d'objets de soin posés au hasard sur la carte au lancement
    private static final int NB_OBJETS_SOIN = 10;
    // Nombre de coffres rouges de prestige (butin épique ou mythique) dans la salle du boss final
    private static final int NB_COFFRES_PRESTIGE = 3;
    // Durée de maintien de la touche E pour ouvrir ou fermer un coffre (2 secondes à 60 images/s)
    private static final int FRAMES_MAINTIEN_COFFRE = 120;
    // Marge au-dessus du sprite pour la barre de vie des monstres
    private static final int MARGE_BARRE = GamePanel.TILE_SIZE / 4;
    // Effet Soin : PV rendus au joueur pour chaque monstre tué
    private static final int PV_SOIN_PAR_MONSTRE_TUE = 1;
    // Effet Électrique : distance maximale du saut de l'arc, en pixels
    private static final double PORTEE_ECLAIR = 3 * GamePanel.TILE_SIZE;
    // Explosion du bouclier mythique : rayon de 2 mètres (1 mètre = 1 tuile) autour du centre du joueur
    private static final double RAYON_EXPLOSION = 2 * GamePanel.TILE_SIZE;
    // Cartes reliées en chemin linéaire : la porte « suivante » de l'une mène à la porte « précédente » de la suivante.
    // La carte de départ n'a pas de porte précédente et la salle du boss, au bout du chemin, pas de porte suivante.
    private static final List<Carte> CARTES = List.of(
            new Carte("/res/map/depart.txt", Porte.Cote.DROITE, null, false),
            new Carte("/res/map/desert.txt", Porte.Cote.BAS, Porte.Cote.HAUT, false),
            new Carte("/res/map/station.txt", Porte.Cote.DROITE, Porte.Cote.HAUT, false),
            new Carte("/res/map/ruines.txt", Porte.Cote.BAS, Porte.Cote.GAUCHE, false),
            // Salle du boss final : cul-de-sac au bout du chemin, on y entre par le nord (depuis ruines)
            new Carte("/res/map/arene.txt", null, Porte.Cote.HAUT, true)
    );
    // Case (ligne, colonne) où le joueur apparaît au lancement ; sert aussi de référence pour placer les portes
    private static final int LIGNE_APPARITION = 10;
    private static final int COLONNE_APPARITION = 10;
    // Marge (en pixels) autour de la hitbox du joueur pour détecter qu'il touche une porte solide
    private static final int MARGE_CONTACT_PORTE = 8;

    /**
     * Une carte du monde et les côtés où sont encastrées ses deux portes
     * @param chemin le chemin du fichier de la carte dans les ressources
     * @param coteSuivante le côté de la porte vers la carte suivante, null pour la dernière carte
     * @param cotePrecedente le côté de la porte vers la carte précédente, null pour la première carte
     * @param salleFinale true pour la salle du boss final : ni monstre, ni araignée, ni soin, seulement
     *                    le boss final et NB_COFFRES_PRESTIGE coffres rouges au butin épique ou mythique
     */
    private record Carte(String chemin, Porte.Cote coteSuivante, Porte.Cote cotePrecedente, boolean salleFinale) {}

    private final Player player;
    // Transmet au joueur l'expérience des ennemis tués
    private final MediateurExperience mediateurExperience;
    private final List<Entity> entities;
    private final List<Balle> balles;
    // Arcs des armes électriques, visibles quelques images
    private final List<Eclair> eclairs = new ArrayList<>();
    // Ondes des explosions de bouclier, visibles quelques images
    private final List<Explosion> explosions = new ArrayList<>();
    private final MouseHandler mouseHandler;
    private final Camera camera = new Camera();
    private final KeyHandler keyHandler;
    private final Random random = new Random();
    // Tout ce qui suit dépend de la carte courante et est recréé à chaque passage de porte
    private int indexCarte;
    private TileManager tileManager;
    private CollisionChecker collisionChecker;
    private Graphe graphe;
    // Distances de chaque case jusqu'au joueur, partagées par tous les monstres
    private ChampDeDistances champ;
    private GrilleOccupation occupation;
    private List<Coffre> coffres;
    // Objets au sol : soins éparpillés au lancement et contenu des coffres ouverts
    private List<ObjetAuSol> objetsAuSol;
    // Portes de la carte courante (vers la carte suivante et la précédente)
    private List<Porte> portes;
    // Une porte ne se déclenche qu'après que le joueur s'en est éloigné (il arrive collé à l'une d'elles)
    private boolean portesArmees;
    // Coffre à côté du joueur avec lequel il peut interagir, null s'il n'y en a aucun
    private Coffre coffreProche;
    // Images pendant lesquelles E a été maintenue sur le coffre proche
    private int framesMaintien;
    // Après une bascule, E doit être relâchée avant d'en déclencher une autre
    private boolean attendreRelachement;

    public World(KeyHandler keyHandler, MouseHandler mouseHandler) {
        this.entities = new ArrayList<>();
        this.balles = new ArrayList<>();
        this.mouseHandler = mouseHandler;
        this.keyHandler = keyHandler;
        // Le vérificateur de collisions est fourni par chargerCarte, juste après
        this.player = new Player(
                new Vector2D(0, 0),
                new Vector2D(0, 0),
                5.0,
                10,
                keyHandler,
                null
        );
        this.mediateurExperience = new MediateurExperience(this.player);
        chargerCarte(0, -1);
    }

    /**
     * Charge une carte et repeuple le monde : coffres, objets de soin et monstres sont recréés,
     * les balles en vol disparaissent. Le joueur garde ses PV, son bouclier et ses armes.
     * Il arrive devant la porte qui ramène à la carte d'où il vient, ou sur la case
     * (LIGNE_APPARITION, COLONNE_APPARITION) au lancement.
     * @param index l'indice de la carte dans CARTES
     * @param provenance l'indice de la carte quittée, ou -1 au lancement
     */
    private void chargerCarte(int index, int provenance) {
        Carte carte = CARTES.get(index);
        this.indexCarte = index;
        this.tileManager = new TileManager(carte.chemin());
        this.collisionChecker = new CollisionChecker(this.tileManager);
        this.graphe = new Graphe(this.tileManager);

        // Portes cherchées avant les coffres : leur emplacement ne dépend que de la carte
        ChampDeDistances depuisApparition = new ChampDeDistances(this.graphe);
        depuisApparition.calculer(this.graphe.GetSommet(LIGNE_APPARITION, COLONNE_APPARITION));
        this.portes = new ArrayList<>(2);
        ajouterPorte(carte, carte.coteSuivante(), carteSuivante(index), depuisApparition);
        ajouterPorte(carte, carte.cotePrecedente(), cartePrecedente(index), depuisApparition);

        Vector2D arrivee = new Vector2D(COLONNE_APPARITION * GamePanel.TILE_SIZE, LIGNE_APPARITION * GamePanel.TILE_SIZE);
        for (Porte porte : this.portes) {
            if (porte.getCarteCible() == provenance) {
                arrivee = porte.getPositionArrivee();
                break;
            }
        }
        this.player.arriverSurCarte(this.collisionChecker, arrivee.getX(), arrivee.getY());
        this.portesArmees = false;
        this.entities.clear();
        this.entities.add(this.player);
        this.balles.clear();
        this.eclairs.clear();
        this.coffreProche = null;
        this.framesMaintien = 0;

        // Aucun coffre ne doit boucher l'accès à une porte
        List<Sommet> devantPortes = new ArrayList<>();
        for (Porte porte : this.portes) {
            devantPortes.addAll(porte.getDevant());
        }
        // Les coffres sont posés avant le calcul des distances : leurs cases sont retirées du graphe
        this.coffres = carte.salleFinale()
                ? GenerateurCoffres.generer(NB_COFFRES_PRESTIGE, TypeCoffre.ROUGE, this.graphe, this.collisionChecker,
                        caseDuJoueur(), devantPortes, random)
                : GenerateurCoffres.generer(NB_COFFRES, this.graphe, this.collisionChecker, caseDuJoueur(),
                        devantPortes, random);
        this.champ = new ChampDeDistances(this.graphe);
        this.champ.calculer(caseDuJoueur());
        this.occupation = new GrilleOccupation(this.graphe.getNbLignes(), this.graphe.getNbColonnes());
        if (carte.salleFinale()) {
            // Ni soin, ni monstre, ni araignée : seul le boss final, posé au plus près du centre de la carte (l'arène)
            this.objetsAuSol = new ArrayList<>();
            Sommet centre = this.graphe.GetSommet(this.graphe.getNbLignes() / 2, this.graphe.getNbColonnes() / 2);
            BossGeant bossFinal = GenerateurMonstres.placerBoss(TypeBoss.BOSS_FINAL, this.graphe, this.champ,
                    this.occupation, this.player, centre, random);
            if (bossFinal != null) {
                this.entities.add(bossFinal);
            }
            this.camera.centrerSur(this.player);
            return;
        }
        this.objetsAuSol = new ArrayList<>(GenerateurObjetsSoin.generer(NB_OBJETS_SOIN, this.graphe, caseDuJoueur(), random));
        // Le boss réserve son bloc de 2x2 cases avant que les monstres ne prennent les leurs
        BossGeant araignee = GenerateurMonstres.placerBoss(TypeBoss.ARAIGNEE, this.graphe, this.champ, this.occupation,
                this.player, null, random);
        if (araignee != null) {
            this.entities.add(araignee);
        }
        this.entities.addAll(GenerateurMonstres.generer(GenerateurMonstres.typesAleatoires(NB_MONSTRES, random),
                this.graphe, this.champ, this.occupation, this.player, random));
        this.camera.centrerSur(this.player);
    }

    /**
     * Cherche et ajoute aux portes de la carte courante celle qui mène à la carte cible, s'il y en a une
     * @param carte la carte courante
     * @param cote le côté de la porte, null si la carte n'a pas de porte dans cette direction
     * @param carteCible l'indice de la carte vers laquelle mène la porte, -1 s'il n'y en a pas
     * @param depuisApparition les distances depuis le point d'apparition
     */
    private void ajouterPorte(Carte carte, Porte.Cote cote, int carteCible, ChampDeDistances depuisApparition) {
        if (cote == null || carteCible < 0) {
            return;
        }
        Porte porte = Porte.trouver(this.tileManager, this.graphe, depuisApparition, cote, carteCible);
        if (porte != null) {
            this.portes.add(porte);
        } else {
            System.err.println("Aucun muret pour une porte sur " + carte.chemin());
        }
    }

    /**
     * Indice de la carte suivante sur le chemin du jeu
     * @param index l'indice d'une carte dans CARTES
     * @return l'indice de la carte suivante, ou -1 si la carte n'a pas de porte suivante (fin du chemin)
     */
    static int carteSuivante(int index) {
        return index + 1 < CARTES.size() && CARTES.get(index).coteSuivante() != null ? index + 1 : -1;
    }

    /**
     * Indice de la carte précédente sur le chemin du jeu
     * @param index l'indice d'une carte dans CARTES
     * @return l'indice de la carte précédente, ou -1 si la carte n'a pas de porte précédente (début du chemin)
     */
    static int cartePrecedente(int index) {
        return index > 0 && CARTES.get(index).cotePrecedente() != null ? index - 1 : -1;
    }

    /**
     * Indique si une carte est la salle du boss final
     * @param index l'indice d'une carte dans CARTES
     * @return true pour la salle du boss final
     */
    static boolean estSalleFinale(int index) {
        return CARTES.get(index).salleFinale();
    }

    /**
     * Nombre de cartes du monde
     * @return la taille de CARTES
     */
    static int nbCartes() {
        return CARTES.size();
    }

    /**
     * Charge la carte associée à la porte que le joueur touche. Les portes étant solides,
     * le contact se teste sur la hitbox élargie de MARGE_CONTACT_PORTE pixels.
     * Juste après une arrivée, il faut d'abord ne plus toucher aucune porte.
     * @return true si la carte vient de changer
     */
    private boolean franchirPorte() {
        Rectangle hitbox = this.player.getHitbox();
        Rectangle contact = new Rectangle(
                (int) Math.floor(this.player.getPosition().getX()) + hitbox.x - MARGE_CONTACT_PORTE,
                (int) Math.floor(this.player.getPosition().getY()) + hitbox.y - MARGE_CONTACT_PORTE,
                hitbox.width + 2 * MARGE_CONTACT_PORTE,
                hitbox.height + 2 * MARGE_CONTACT_PORTE);
        Porte touchee = null;
        for (Porte porte : this.portes) {
            if (porte.getZone().intersects(contact)) {
                touchee = porte;
                break;
            }
        }
        if (!this.portesArmees) {
            this.portesArmees = touchee == null;
            return false;
        }
        if (touchee == null) {
            return false;
        }
        chargerCarte(touchee.getCarteCible(), this.indexCarte);
        return true;
    }

    /**
     * Met à jour les entités du monde, les tirs du joueur et les balles en vol
     */
    public void update() {
        // Le joueur bouge d'abord : les monstres suivent ensuite le champ calculé depuis sa nouvelle case
        this.player.update();
        if (franchirPorte()) {
            // Nouvelle carte déjà prête : on reprend la mise à jour à l'image suivante
            return;
        }
        this.champ.calculer(caseDuJoueur());
        for (Entity entity : this.entities) {
            if (entity != this.player) {
                // Brûlure et acide grignotent les PV avant le déplacement
                entity.subirDegats(entity.getAlterations().update());
                entity.update();
            }
        }
        exploser();
        this.camera.centrerSur(this.player);
        interagirAvecCoffres();
        ramasserObjets();

        // La souris est en coordonnées écran : on lui ajoute la caméra pour viser dans le monde
        this.player.viser(this.mouseHandler.getX() + this.camera.getX(), this.mouseHandler.getY() + this.camera.getY());
        // Chaque cran de molette passe à l'arme suivante (ou précédente)
        int crans = this.mouseHandler.consommerCransMolette();
        if (crans != 0) {
            this.player.changerArme(crans);
        }
        // Sans arme portée dans l'inventaire, le clic ne fait rien
        if (this.mouseHandler.isClicGauche() && this.player.getArme() != null) {
            this.balles.addAll(this.player.getArme().tirer(this.player.getPointDeTir(), this.player.getAngleVisee()));
        }

        for (Balle balle : this.balles) {
            balle.guider(this.entities, this.player);
            balle.update();
            toucher(balle);
        }
        this.balles.removeIf(balle -> !balle.isActive());
        for (Eclair eclair : this.eclairs) {
            eclair.update();
        }
        this.eclairs.removeIf(eclair -> !eclair.isActive());
        for (Explosion explosion : this.explosions) {
            explosion.update();
        }
        this.explosions.removeIf(explosion -> !explosion.isActive());
        // Les monstres tués disparaissent ; le joueur reste pour l'écran Game Over
        this.entities.removeIf(this::retirerSiMort);
    }

    /**
     * Repère le coffre voisin du joueur et l'ouvre (ou le ferme) quand E est maintenue
     * FRAMES_MAINTIEN_COFFRE images d'affilée. Relâcher E ou s'éloigner remet la jauge à zéro.
     */
    private void interagirAvecCoffres() {
        Sommet caseJoueur = caseDuJoueur();
        Coffre proche = null;
        for (Coffre coffre : this.coffres) {
            if (coffre.estAdjacent(caseJoueur)) {
                proche = coffre;
                break;
            }
        }
        if (proche != this.coffreProche) {
            this.coffreProche = proche;
            this.framesMaintien = 0;
        }

        if (!this.keyHandler.isInteragir()) {
            this.framesMaintien = 0;
            this.attendreRelachement = false;
            return;
        }
        if (this.coffreProche == null || this.attendreRelachement) {
            return;
        }
        this.framesMaintien++;
        if (this.framesMaintien >= FRAMES_MAINTIEN_COFFRE) {
            this.coffreProche.basculer();
            if (this.coffreProche.fouiller()) {
                int niveau = this.player.getProgression().getNiveauEffectif();
                this.objetsAuSol.addAll(CARTES.get(this.indexCarte).salleFinale()
                        ? GenerateurButin.viderPrestige(this.coffreProche, this.graphe, this.objetsAuSol, niveau, this.random)
                        : GenerateurButin.vider(this.coffreProche, this.graphe, this.objetsAuSol, niveau, this.random));
            }
            this.framesMaintien = 0;
            this.attendreRelachement = true;
        }
    }

    /**
     * Applique et retire l'objet (soin, arme ou bouclier) posé sur la case du joueur, s'il peut le ramasser
     */
    private void ramasserObjets() {
        Sommet caseJoueur = caseDuJoueur();
        this.objetsAuSol.removeIf(objet -> {
            if (objet.getCase() != caseJoueur || !objet.peutEtreRamassePar(this.player)) {
                return false;
            }
            objet.appliquer(this.player);
            return true;
        });
    }

    /**
     * Prévient une entité morte qu'elle quitte le monde ; le joueur reste pour l'écran Game Over
     * @param entity l'entité à tester
     * @return true si l'entité doit être retirée de la liste
     */
    private boolean retirerSiMort(Entity entity) {
        if (entity == this.player || !entity.estMort()) {
            return false;
        }
        this.mediateurExperience.recompenser(entity);
        entity.retirerDuMonde();
        if (entity instanceof BossGeant boss && boss.getType() == TypeBoss.BOSS_FINAL) {
            lacherArmeDuBoss(boss);
        }
        return true;
    }

    /**
     * Pose le Smug Leopold, l'arme unique du boss final, sur la case où il vient de mourir
     * (ou sous le joueur si cette case n'est pas sur la carte)
     * @param boss le boss final tué
     */
    private void lacherArmeDuBoss(BossGeant boss) {
        Sommet case_ = this.graphe.GetSommet((int) Math.floor(centreY(boss) / GamePanel.TILE_SIZE),
                (int) Math.floor(centreX(boss) / GamePanel.TILE_SIZE));
        if (case_ == null || !this.graphe.estTraversable(case_)) {
            case_ = caseDuJoueur();
        }
        SmugLeopold arme = new SmugLeopold();
        arme.avecNiveau(this.player.getProgression().getNiveauEffectif());
        this.objetsAuSol.add(new ArmeAuSol(arme, case_));
    }

    /**
     * Case où se trouve le centre de la hitbox du joueur
     * @return le sommet correspondant, ou null hors de la carte
     */
    private Sommet caseDuJoueur() {
        Rectangle hitbox = this.player.getHitbox();
        double centreX = this.player.getPosition().getX() + hitbox.x + hitbox.width / 2.0;
        double centreY = this.player.getPosition().getY() + hitbox.y + hitbox.height / 2.0;
        return this.graphe.GetSommet((int) Math.floor(centreY / GamePanel.TILE_SIZE), (int) Math.floor(centreX / GamePanel.TILE_SIZE));
    }

    /**
     * Arrête la balle si elle touche un mur (sauf si elle les traverse), ou blesse le premier monstre
     * qu'elle peut toucher ; une balle perforante continue alors sa course
     * @param balle la balle à tester
     */
    private void toucher(Balle balle) {
        double x = balle.getPosition().getX();
        double y = balle.getPosition().getY();
        if (!balle.traverseMurs() && !this.collisionChecker.estLibre(x, y)) {
            balle.desactiver();
            return;
        }
        for (Entity entity : this.entities) {
            if (entity == this.player || entity.estMort() || !balle.peutToucher(entity)) {
                continue;
            }
            Rectangle hitbox = entity.getHitbox();
            double gauche = entity.getPosition().getX() + hitbox.x;
            double haut = entity.getPosition().getY() + hitbox.y;
            if (x >= gauche && x < gauche + hitbox.width && y >= haut && y < haut + hitbox.height) {
                entity.subirDegats(balle.getDegats());
                for (Effet effet : balle.getEffets()) {
                    appliquerEffet(effet, balle, entity);
                }
                balle.apresImpact(entity);
                return;
            }
        }
    }

    /**
     * Applique un effet d'une balle d'arme épique ou mythique à l'entité qu'elle vient de toucher
     * (l'effet Guérison agit sur le joueur, pas à l'impact)
     * @param effet l'effet à appliquer
     * @param balle la balle qui a touché
     * @param touchee l'entité touchée, qui a déjà subi les dégâts de la balle
     */
    private void appliquerEffet(Effet effet, Balle balle, Entity touchee) {
        switch (effet) {
            case SOIN -> {
                if (touchee.estMort()) {
                    this.player.soignerParArme(PV_SOIN_PAR_MONSTRE_TUE);
                }
            }
            case FEU -> touchee.getAlterations().enflammer();
            case ACIDE -> touchee.getAlterations().ronger();
            case ELECTRIQUE -> propagerEclair(touchee, balle.getDegats());
            case GUERISON -> { }
        }
    }

    /**
     * Fait sauter un arc électrique de l'entité touchée vers le monstre vivant le plus proche,
     * à moins de PORTEE_ECLAIR pixels, qui subit les mêmes dégâts que la balle
     * @param touchee l'entité touchée par la balle
     * @param degats les dégâts de la balle
     */
    private void propagerEclair(Entity touchee, int degats) {
        double departX = centreX(touchee);
        double departY = centreY(touchee);
        Entity plusProche = null;
        double meilleure = PORTEE_ECLAIR * PORTEE_ECLAIR;
        for (Entity entity : this.entities) {
            if (entity == this.player || entity == touchee || entity.estMort()) {
                continue;
            }
            double dx = centreX(entity) - departX;
            double dy = centreY(entity) - departY;
            double distance = dx * dx + dy * dy;
            if (distance < meilleure) {
                meilleure = distance;
                plusProche = entity;
            }
        }
        if (plusProche != null) {
            plusProche.subirDegats(degats);
            this.eclairs.add(new Eclair(departX, departY, centreX(plusProche), centreY(plusProche)));
        }
    }

    /**
     * Bouclier mythique : dès qu'un monstre vivant entre dans le rayon et que l'explosion est rechargée,
     * tous les monstres à moins de RAYON_EXPLOSION du joueur subissent la capacité du bouclier,
     * augmentée selon le niveau effectif du joueur, en dégâts
     */
    private void exploser() {
        double x = centreX(this.player);
        double y = centreY(this.player);
        List<Entity> touchees = new ArrayList<>();
        for (Entity entity : this.entities) {
            if (entity != this.player && !entity.estMort()
                    && Math.hypot(centreX(entity) - x, centreY(entity) - y) <= RAYON_EXPLOSION) {
                touchees.add(entity);
            }
        }
        if (touchees.isEmpty() || !this.player.declencherExplosion()) {
            return;
        }
        // Même courbe que les PV des monstres, au niveau effectif du joueur : l'explosion reste utile en avançant
        int degats = Progression.statistiqueAuNiveau(this.player.getInventaire().getBouclier().getCapacite(),
                this.player.getNiveau());
        for (Entity entity : touchees) {
            entity.subirDegats(degats);
        }
        this.explosions.add(new Explosion(x, y, RAYON_EXPLOSION));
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

    /**
     * Dessine le contenu du monde, avec une caméra centrée sur le joueur.
     * Seuls les tuiles, entités et balles visibles à l'écran sont dessinés.
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        g2.translate(-this.camera.getX(), -this.camera.getY());
        this.tileManager.render(g2, this.camera);
        int taille = GamePanel.TILE_SIZE;
        // Les coffres sont posés au sol : dessinés avant les entités qui passent devant
        for (Coffre coffre : this.coffres) {
            if (this.camera.estVisible(coffre.getX(), coffre.getHaut(), coffre.getLargeur(), coffre.getHauteur())) {
                coffre.render(g2);
            }
        }
        // Les portes recouvrent leur muret
        for (Porte porte : this.portes) {
            Rectangle zone = porte.getZone();
            if (this.camera.estVisible(zone.x, zone.y, zone.width, zone.height)) {
                porte.render(g2);
            }
        }
        // Les objets (soins, armes) aussi sont au sol
        for (ObjetAuSol objet : this.objetsAuSol) {
            int x = objet.getCase().getCoordonnees().colonne() * taille;
            int y = objet.getCase().getCoordonnees().ligne() * taille;
            if (this.camera.estVisible(x, y, taille, taille)) {
                objet.render(g2);
            }
        }
        for (Entity entity : this.entities) {
            int x = (int) Math.round(entity.getPosition().getX());
            int y = (int) Math.round(entity.getPosition().getY());
            int tailleSprite = entity.getTailleSprite();
            if (this.camera.estVisible(x, y - MARGE_BARRE, tailleSprite, tailleSprite + MARGE_BARRE)) {
                entity.render(g2);
                entity.getAlterations().render(g2, x, y, tailleSprite);
            }
        }
        for (Balle balle : this.balles) {
            int x = (int) Math.round(balle.getPosition().getX());
            int y = (int) Math.round(balle.getPosition().getY());
            if (this.camera.estVisible(x - taille / 2, y - taille / 2, taille, taille)) {
                balle.render(g2);
            }
        }
        for (Eclair eclair : this.eclairs) {
            eclair.render(g2);
        }
        for (Explosion explosion : this.explosions) {
            explosion.render(g2);
        }
        // Indication par-dessus tout le reste : touche E ou jauge de maintien
        if (this.coffreProche != null) {
            this.coffreProche.renderInteraction(g2, (double) this.framesMaintien / FRAMES_MAINTIEN_COFFRE);
        }
    }

    /**
     * getter de l'attribut player
     * @return un Player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * getter de l'attribut tileManager
     * @return un TileManager
     */
    public TileManager getTileManager() {
        return tileManager;
    }

    /**
     * getter de la caméra
     * @return la Camera qui suit le joueur
     */
    public Camera getCamera() {
        return camera;
    }

    /**
     * getter des coffres de la carte courante
     * @return la liste des coffres
     */
    public List<Coffre> getCoffres() {
        return coffres;
    }

    /**
     * getter des portes de la carte courante
     * @return la liste des portes (vers la carte suivante et la précédente)
     */
    public List<Porte> getPortes() {
        return portes;
    }

    /**
     * getter de l'indice de la carte courante sur le chemin du jeu
     * @return l'indice dans CARTES (0 pour la carte de départ)
     */
    public int getIndexCarte() {
        return indexCarte;
    }

    /**
     * Nom de la carte courante, tiré de son fichier (ex. "/res/map/desert.txt" donne "DESERT")
     * @return le nom en capitales
     */
    public String getNomCarte() {
        String chemin = CARTES.get(this.indexCarte).chemin();
        String fichier = chemin.substring(chemin.lastIndexOf('/') + 1);
        int point = fichier.lastIndexOf('.');
        return (point > 0 ? fichier.substring(0, point) : fichier).toUpperCase();
    }

    /**
     * getter de l'attribut graphe
     * @return un Graphe
     */
    public Graphe getGraphe() {
        return graphe;
    }
}