package ui;

import entity.Player;
import main.GamePanel;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Interface fixe à l'écran : santé et bouclier du joueur en haut à gauche et, en dessous, le panneau de l'arme tenue
 * (AffichageArme), prévenu par le joueur à chaque changement d'arme, et la barre d'expérience en bas (BarreExperience),
 * ainsi que la célébration de montée de niveau (AnimationNiveau)
 */
public class Hud {
    private static final Color BORD_PANNEAU = new Color(0x8a, 0x6a, 0x4a);
    private static final Color FOND_PANNEAU = new Color(0x22, 0x18, 0x14);
    private static final String LIBELLE = "PV";
    // PV retirés à la traînée de dégâts à chaque image (1 PV en environ 30 images)
    private static final double VITESSE_TRAINEE = 1.0 / 30;

    private final Player player;
    // PV affichés par la traînée : rattrapent progressivement les PV réels après des dégâts
    private double pvTrainee;
    // Même principe pour les points de bouclier
    private double bouclierTrainee;
    private final AffichageArme affichageArme;
    private final BarreExperience barreExperience;
    private final AnimationNiveau animationNiveau;

    public Hud(Player player) {
        this.player = player;
        this.affichageArme = new AffichageArme(player.getArme());
        this.barreExperience = new BarreExperience(player.getProgression());
        this.animationNiveau = new AnimationNiveau(player.getProgression());
        player.setEcouteurArme(this.affichageArme::afficher);
        this.pvTrainee = player.getPv();
        this.bouclierTrainee = player.getPvBouclier();
    }

    /**
     * Fait avancer les animations de l'interface (célébration de montée de niveau)
     */
    public void update() {
        animationNiveau.update();
    }

    /**
     * Dessine le panneau de santé : libellé "PV", grande barre de vie et compteur "pv/pvMax",
     * puis, juste en dessous, la barre bleue du bouclier, toujours plus courte que celle de la vie,
     * suivie, avec un bouclier mythique, de la jauge orange de recharge de son explosion.
     * Doit être appelée en coordonnées écran, sans la translation de la caméra.
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        int p = GamePanel.SCALE;
        int taillePixelTexte = 2 * p;
        int marge = 8 * p;
        int largeurBarre = 120 * p;
        int hauteurBarre = 16 * p;
        // Largeur fixe, indépendante des points max : le bouclier reste visuellement secondaire
        int largeurBouclier = largeurBarre * 2 / 3 / p * p;
        int hauteurBouclier = 9 * p;
        int bouclierY = marge + hauteurBarre + 2 * p;
        int texteY = marge + (hauteurBarre - PolicePixel.hauteur(taillePixelTexte)) / 2;
        int barreX = marge + PolicePixel.largeur(LIBELLE, taillePixelTexte) + 4 * p;

        // Panneau de fond pour rester lisible sur n'importe quelle tuile : bordure claire puis fond sombre
        int bord = 3 * p;
        int panneauLargeur = barreX + largeurBarre + bord - (marge - bord);
        int panneauHauteur = bouclierY + hauteurBouclier + bord - (marge - bord);
        dessinerPanneau(g2, marge - bord, marge - bord, panneauLargeur, panneauHauteur);

        PolicePixel.dessiner(g2, LIBELLE, marge, texteY, taillePixelTexte);
        // La traînée descend doucement vers les PV réels, mais suit un soin immédiatement
        pvTrainee = Math.max(player.getPv(), pvTrainee - VITESSE_TRAINEE);
        BarreDeVie.dessiner(g2, barreX, marge, largeurBarre, hauteurBarre, player.getPv(), player.getPvMax(), pvTrainee);

        String compteur = player.getPv() + "/" + player.getPvMax();
        int texteX = barreX + (largeurBarre - PolicePixel.largeur(compteur, taillePixelTexte)) / 2;
        PolicePixel.dessiner(g2, compteur, texteX, texteY, taillePixelTexte);

        // Barre du bouclier, alignée à gauche sous la barre de vie, avec son propre compteur
        bouclierTrainee = Math.max(player.getPvBouclier(), bouclierTrainee - VITESSE_TRAINEE);
        BarreDeVie.dessiner(g2, barreX, bouclierY, largeurBouclier, hauteurBouclier,
                player.getPvBouclier(), player.getPvBouclierMax(), bouclierTrainee, BarreDeVie.Teinte.BOUCLIER);
        String compteurBouclier = player.getPvBouclier() + "/" + player.getPvBouclierMax();
        int petitTexte = p;
        PolicePixel.dessiner(g2, compteurBouclier,
                barreX + (largeurBouclier - PolicePixel.largeur(compteurBouclier, petitTexte)) / 2,
                bouclierY + (hauteurBouclier - PolicePixel.hauteur(petitTexte)) / 2, petitTexte);

        // Jauge de l'explosion dans la place laissée à droite du bouclier : se remplit pendant la recharge
        if (player.aUneExplosion()) {
            int jaugeX = barreX + largeurBouclier + 2 * p;
            int largeurJauge = largeurBarre - largeurBouclier - 2 * p;
            int attente = player.getAttenteExplosion();
            int charge = Player.RECHARGE_EXPLOSION - attente;
            BarreDeVie.dessiner(g2, jaugeX, bouclierY, largeurJauge, hauteurBouclier,
                    charge, Player.RECHARGE_EXPLOSION, charge, BarreDeVie.Teinte.EXPERIENCE);
            // Secondes restantes arrondies au-dessus, pour n'afficher 0 qu'une fois prête
            String texteJauge = attente == 0 ? "PRET" : (attente + 59) / 60 + "S";
            PolicePixel.dessiner(g2, texteJauge,
                    jaugeX + (largeurJauge - PolicePixel.largeur(texteJauge, petitTexte)) / 2,
                    bouclierY + (hauteurBouclier - PolicePixel.hauteur(petitTexte)) / 2, petitTexte);
        }

        // Panneau de l'arme, collé sous celui de la santé et aussi large que lui
        int armeY = marge - bord + panneauHauteur + 2 * p;
        affichageArme.render(g2, marge - bord, armeY, panneauLargeur, panneauHauteur);

        // Barre d'expérience et niveau, centrés en bas de l'écran
        barreExperience.render(g2);

        // Célébration "NEXT LEVEL", par-dessus le reste de l'interface
        animationNiveau.render(g2);
    }

    /**
     * Dessine un panneau de fond pour rester lisible sur n'importe quelle tuile : bordure claire puis fond sombre
     * @param g2 le contexte graphique 2D
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     * @param largeur largeur totale, bordure comprise
     * @param hauteur hauteur totale, bordure comprise
     */
    static void dessinerPanneau(Graphics2D g2, int x, int y, int largeur, int hauteur) {
        int p = GamePanel.SCALE;
        g2.setColor(BORD_PANNEAU);
        g2.fillRect(x, y, largeur, hauteur);
        g2.setColor(FOND_PANNEAU);
        g2.fillRect(x + p, y + p, largeur - 2 * p, hauteur - 2 * p);
    }
}
