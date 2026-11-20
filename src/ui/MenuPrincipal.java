package ui;

import input.KeyHandler;
import input.MouseHandler;
import main.GamePanel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Menu principal affiché au lancement, avant que la partie ne commence : il propose de jouer ou de quitter.
 * On choisit une option avec Z / S puis Entrée, ou directement à la souris (survol puis clic).
 */
public class MenuPrincipal {
    private static final Color VOILE = new Color(0, 0, 0, 190);
    private static final Color FOND = new Color(0x14, 0x0e, 0x0b);
    private static final Color BORD = new Color(0x5a, 0x48, 0x38);
    private static final Color SELECTION = new Color(0xf5, 0xd0, 0x8a);
    private static final Color FOND_SELECTION = new Color(0x3a, 0x2c, 0x20);
    private static final String TITRE = "2D ADVENTURE";

    private static final int JOUER = 0;
    private static final int QUITTER = 1;
    private static final int NB_OPTIONS = 2;

    private static final int P = GamePanel.SCALE;
    private static final int TAILLE_TITRE = 9 * P;
    private static final int TAILLE_OPTION = 4 * P;
    private static final int LARGEUR_OPTION = 160 * P;
    private static final int HAUTEUR_OPTION = 26 * P;
    private static final int ESPACE_OPTION = 10 * P;
    private static final int TITRE_Y = GamePanel.SCREEN_HEIGHT / 4;
    private static final int OPTIONS_Y = GamePanel.SCREEN_HEIGHT / 2;

    private int selection = JOUER;
    // États de l'image précédente, pour ne réagir qu'à l'appui (pas au maintien)
    private boolean hautPrecedent;
    private boolean basPrecedent;
    private boolean validerPrecedent;
    private boolean clicPrecedent;
    // Position du curseur à l'image précédente : le survol ne change la sélection que si la souris bouge
    private int sourisXPrecedente = -1;
    private int sourisYPrecedente = -1;

    /**
     * Met à jour le menu : navigation au clavier ou à la souris, puis action de l'option validée.
     * « Quitter » ferme le jeu ; « Jouer » est signalé à l'appelant, qui lance la partie.
     * Le clic valide au relâchement, pour qu'il ne se prolonge pas en tir une fois la partie lancée.
     * @param touches le clavier (navigation et validation)
     * @param souris la souris (survol et clic sur une option)
     * @return true si le joueur a choisi « Jouer »
     */
    public boolean update(KeyHandler touches, MouseHandler souris) {
        boolean haut = touches.getUp() == 1;
        boolean bas = touches.getDown() == 1;
        boolean valider = touches.isValider();
        boolean clic = souris.isClicGauche();
        if (haut && !this.hautPrecedent) {
            this.selection = (this.selection + NB_OPTIONS - 1) % NB_OPTIONS;
        }
        if (bas && !this.basPrecedent) {
            this.selection = (this.selection + 1) % NB_OPTIONS;
        }
        int survolee = optionSous(souris.getX(), souris.getY());
        boolean sourisBougee = souris.getX() != this.sourisXPrecedente || souris.getY() != this.sourisYPrecedente;
        this.sourisXPrecedente = souris.getX();
        this.sourisYPrecedente = souris.getY();
        if (survolee >= 0 && sourisBougee) {
            this.selection = survolee;
        }
        boolean valide = (valider && !this.validerPrecedent)
                || (!clic && this.clicPrecedent && survolee >= 0 && survolee == this.selection);
        this.hautPrecedent = haut;
        this.basPrecedent = bas;
        this.validerPrecedent = valider;
        this.clicPrecedent = clic;
        if (!valide) {
            return false;
        }
        if (this.selection == QUITTER) {
            System.exit(0);
        }
        return true;
    }

    /**
     * Renvoie l'option située sous un point de l'écran
     * @param x abscisse en coordonnées écran
     * @param y ordonnée en coordonnées écran
     * @return l'indice de l'option, ou -1 si le point n'est sur aucune option
     */
    private static int optionSous(int x, int y) {
        for (int i = 0; i < NB_OPTIONS; i++) {
            if (zoneOption(i).contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Calcule le rectangle d'une option, en coordonnées écran
     * @param i l'indice de l'option
     * @return la zone cliquable de l'option
     */
    private static Rectangle zoneOption(int i) {
        int x = (GamePanel.SCREEN_WIDTH - LARGEUR_OPTION) / 2;
        int y = OPTIONS_Y + i * (HAUTEUR_OPTION + ESPACE_OPTION);
        return new Rectangle(x, y, LARGEUR_OPTION, HAUTEUR_OPTION);
    }

    /**
     * Dessine un voile sombre sur le monde, le titre du jeu puis les options.
     * Doit être appelée en coordonnées écran, sans la translation de la caméra.
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        g2.setColor(VOILE);
        g2.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);

        int titreX = (GamePanel.SCREEN_WIDTH - PolicePixel.largeur(TITRE, TAILLE_TITRE)) / 2;
        PolicePixel.dessiner(g2, TITRE, titreX, TITRE_Y, TAILLE_TITRE, SELECTION);

        for (int i = 0; i < NB_OPTIONS; i++) {
            Rectangle zone = zoneOption(i);
            boolean choisie = i == this.selection;
            g2.setColor(choisie ? SELECTION : BORD);
            g2.fillRect(zone.x - P, zone.y - P, zone.width + 2 * P, zone.height + 2 * P);
            g2.setColor(choisie ? FOND_SELECTION : FOND);
            g2.fillRect(zone.x, zone.y, zone.width, zone.height);
            String texte = i == JOUER ? "JOUER" : "QUITTER";
            int texteX = zone.x + (zone.width - PolicePixel.largeur(texte, TAILLE_OPTION)) / 2;
            int texteY = zone.y + (zone.height - PolicePixel.hauteur(TAILLE_OPTION)) / 2;
            PolicePixel.dessiner(g2, texte, texteX, texteY, TAILLE_OPTION, choisie ? SELECTION : Color.WHITE);
        }
    }
}
