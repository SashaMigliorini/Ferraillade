package ui;

import input.KeyHandler;
import input.MouseHandler;
import main.GamePanel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Menu d'options ouvert avec M : il met le jeu en pause et propose de reprendre,
 * d'afficher ou masquer les FPS, ou de quitter le jeu.
 * On choisit une option avec Z / S puis Entrée, ou directement à la souris (survol puis clic).
 */
public class MenuPause {
    private static final Color VOILE = new Color(0, 0, 0, 160);
    private static final Color FOND = new Color(0x14, 0x0e, 0x0b);
    private static final Color BORD = new Color(0x5a, 0x48, 0x38);
    private static final Color SELECTION = new Color(0xf5, 0xd0, 0x8a);
    private static final Color FOND_SELECTION = new Color(0x3a, 0x2c, 0x20);
    private static final String TITRE = "PAUSE";

    private static final int REPRENDRE = 0;
    private static final int FPS = 1;
    private static final int QUITTER = 2;
    private static final int NB_OPTIONS = 3;

    private static final int P = GamePanel.SCALE;
    private static final int LARGEUR = 260 * P;
    private static final int HAUTEUR_OPTION = 22 * P;
    private static final int ESPACE_OPTION = 6 * P;
    private static final int TAILLE_TITRE = 6 * P;
    private static final int TAILLE_OPTION = 3 * P;
    private static final int MARGE = 12 * P;
    private static final int HAUTEUR = MARGE + PolicePixel.hauteur(TAILLE_TITRE) + MARGE
            + NB_OPTIONS * HAUTEUR_OPTION + (NB_OPTIONS - 1) * ESPACE_OPTION + MARGE;
    private static final int X = (GamePanel.SCREEN_WIDTH - LARGEUR) / 2;
    private static final int Y = (GamePanel.SCREEN_HEIGHT - HAUTEUR) / 2;

    private int selection = REPRENDRE;
    // États de l'image précédente, pour ne réagir qu'à l'appui (pas au maintien)
    private boolean hautPrecedent;
    private boolean basPrecedent;
    private boolean validerPrecedent;
    private boolean clicPrecedent;
    private boolean ouvertPrecedent;
    // Position du curseur à l'image précédente : le survol ne change la sélection que si la souris bouge
    private int sourisXPrecedente = -1;
    private int sourisYPrecedente = -1;

    /**
     * Met à jour le menu : navigation au clavier ou à la souris et application de l'option validée.
     * Les touches et le clic déjà enfoncés à l'ouverture sont ignorés jusqu'à leur relâchement.
     * @param touches le clavier (navigation, validation, fermeture du menu)
     * @param souris la souris (survol et clic sur une option)
     */
    public void update(KeyHandler touches, MouseHandler souris) {
        boolean ouvert = touches.isMenuOuvert();
        boolean haut = touches.getUp() == 1;
        boolean bas = touches.getDown() == 1;
        boolean valider = touches.isValider();
        boolean clic = souris.isClicGauche();
        if (!ouvert || !this.ouvertPrecedent) {
            // À la fermeture comme à l'ouverture : on repart de « Reprendre », sans réagir aux touches déjà tenues
            if (!ouvert) {
                this.selection = REPRENDRE;
            }
            memoriser(ouvert, haut, bas, valider, clic);
            return;
        }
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
        boolean valide = (valider && !this.validerPrecedent) || (clic && !this.clicPrecedent && survolee >= 0 && survolee == this.selection);
        memoriser(true, haut, bas, valider, clic);
        if (valide) {
            appliquer(touches);
        }
    }

    /**
     * Applique l'option sélectionnée
     * @param touches le clavier, qui porte l'état du menu et de l'affichage des FPS
     */
    private void appliquer(KeyHandler touches) {
        switch (this.selection) {
            case REPRENDRE -> touches.fermerMenu();
            case FPS -> touches.basculerAfficherFps();
            case QUITTER -> System.exit(0);
            default -> { }
        }
    }

    /**
     * Mémorise l'état des entrées pour la détection d'appui à l'image suivante
     */
    private void memoriser(boolean ouvert, boolean haut, boolean bas, boolean valider, boolean clic) {
        this.ouvertPrecedent = ouvert;
        this.hautPrecedent = haut;
        this.basPrecedent = bas;
        this.validerPrecedent = valider;
        this.clicPrecedent = clic;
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
        int haut = Y + MARGE + PolicePixel.hauteur(TAILLE_TITRE) + MARGE + i * (HAUTEUR_OPTION + ESPACE_OPTION);
        return new Rectangle(X + MARGE, haut, LARGEUR - 2 * MARGE, HAUTEUR_OPTION);
    }

    /**
     * Renvoie le libellé d'une option
     * @param i l'indice de l'option
     * @param touches le clavier, pour connaître l'état de l'affichage des FPS
     * @return le texte affiché
     */
    private static String libelle(int i, KeyHandler touches) {
        return switch (i) {
            case REPRENDRE -> "REPRENDRE";
            case FPS -> "AFFICHER FPS : " + (touches.isAfficherFps() ? "OUI" : "NON");
            default -> "QUITTER LE JEU";
        };
    }

    /**
     * Dessine un voile sur le jeu figé, puis le cadre du menu avec son titre et ses options.
     * Doit être appelée en coordonnées écran, sans la translation de la caméra.
     * @param g2 le contexte graphique 2D
     * @param touches le clavier, pour connaître l'état de l'affichage des FPS
     */
    public void render(Graphics2D g2, KeyHandler touches) {
        g2.setColor(VOILE);
        g2.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
        g2.setColor(BORD);
        g2.fillRect(X - P, Y - P, LARGEUR + 2 * P, HAUTEUR + 2 * P);
        g2.setColor(FOND);
        g2.fillRect(X, Y, LARGEUR, HAUTEUR);

        int titreX = X + (LARGEUR - PolicePixel.largeur(TITRE, TAILLE_TITRE)) / 2;
        PolicePixel.dessiner(g2, TITRE, titreX, Y + MARGE, TAILLE_TITRE, SELECTION);

        for (int i = 0; i < NB_OPTIONS; i++) {
            Rectangle zone = zoneOption(i);
            boolean choisie = i == this.selection;
            g2.setColor(choisie ? SELECTION : BORD);
            g2.fillRect(zone.x - P, zone.y - P, zone.width + 2 * P, zone.height + 2 * P);
            g2.setColor(choisie ? FOND_SELECTION : FOND);
            g2.fillRect(zone.x, zone.y, zone.width, zone.height);
            String texte = libelle(i, touches);
            int texteX = zone.x + (zone.width - PolicePixel.largeur(texte, TAILLE_OPTION)) / 2;
            int texteY = zone.y + (zone.height - PolicePixel.hauteur(TAILLE_OPTION)) / 2;
            PolicePixel.dessiner(g2, texte, texteX, texteY, TAILLE_OPTION, choisie ? SELECTION : Color.WHITE);
        }
    }
}
