package ui;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Police bitmap 3x5 dessinée pixel par pixel, pour un rendu pixel art sans police système
 */
public final class PolicePixel {
    public static final int LARGEUR_GLYPHE = 3;
    public static final int HAUTEUR_GLYPHE = 5;

    private PolicePixel() {}

    /**
     * Dessine un texte en blanc avec une ombre portée noire
     * @param g2 le contexte graphique 2D
     * @param texte le texte (chiffres, '/' et lettres majuscules ; les autres caractères sont laissés vides, les autres caractères sont laissés vides)
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     * @param taille la taille à l'écran d'un pixel de la police
     */
    public static void dessiner(Graphics2D g2, String texte, int x, int y, int taille) {
        dessiner(g2, texte, x, y, taille, Color.WHITE);
    }

    /**
     * Dessine un texte dans la couleur donnée avec une ombre portée noire
     * @param g2 le contexte graphique 2D
     * @param texte le texte (les caractères inconnus sont laissés vides)
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     * @param taille la taille à l'écran d'un pixel de la police
     * @param couleur la couleur du texte
     */
    public static void dessiner(Graphics2D g2, String texte, int x, int y, int taille, Color couleur) {
        int ombre = taille / 2;
        g2.setColor(Color.BLACK);
        dessinerGlyphes(g2, texte, x + ombre, y + ombre, taille);
        g2.setColor(couleur);
        dessinerGlyphes(g2, texte, x, y, taille);
    }

    /**
     * Calcule la largeur à l'écran d'un texte (3 pixels par glyphe + 1 d'espacement)
     * @param texte le texte
     * @param taille la taille à l'écran d'un pixel de la police
     * @return la largeur en pixels
     */
    public static int largeur(String texte, int taille) {
        return texte.isEmpty() ? 0 : (texte.length() * (LARGEUR_GLYPHE + 1) - 1) * taille;
    }

    /**
     * Calcule la hauteur à l'écran d'une ligne de texte
     * @param taille la taille à l'écran d'un pixel de la police
     * @return la hauteur en pixels
     */
    public static int hauteur(int taille) {
        return HAUTEUR_GLYPHE * taille;
    }

    /**
     * Dessine les glyphes d'un texte avec la couleur courante du contexte
     * @param g2 le contexte graphique 2D
     * @param texte le texte à dessiner
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     * @param taille la taille à l'écran d'un pixel de la police
     */
    private static void dessinerGlyphes(Graphics2D g2, String texte, int x, int y, int taille) {
        for (int i = 0; i < texte.length(); i++) {
            int[] lignes = glyphe(texte.charAt(i));
            int glypheX = x + i * (LARGEUR_GLYPHE + 1) * taille;
            for (int ligne = 0; ligne < HAUTEUR_GLYPHE; ligne++) {
                for (int colonne = 0; colonne < LARGEUR_GLYPHE; colonne++) {
                    // Bit de poids fort = colonne de gauche
                    if ((lignes[ligne] >> (LARGEUR_GLYPHE - 1 - colonne) & 1) == 1) {
                        g2.fillRect(glypheX + colonne * taille, y + ligne * taille, taille, taille);
                    }
                }
            }
        }
    }

    /**
     * Renvoie le motif 3x5 d'un caractère, une valeur sur 3 bits par ligne.
     * La police n'a que des capitales : les minuscules sont dessinées en capitales.
     * @param c le caractère
     * @return les 5 lignes du glyphe (vides si le caractère est inconnu)
     */
    private static int[] glyphe(char c) {
        return switch (Character.toUpperCase(c)) {
            case ':' -> new int[]{0b000, 0b010, 0b000, 0b010, 0b000};
            case '0' -> new int[]{0b111, 0b101, 0b101, 0b101, 0b111};
            case '1' -> new int[]{0b010, 0b110, 0b010, 0b010, 0b111};
            case '2' -> new int[]{0b111, 0b001, 0b111, 0b100, 0b111};
            case '3' -> new int[]{0b111, 0b001, 0b111, 0b001, 0b111};
            case '4' -> new int[]{0b101, 0b101, 0b111, 0b001, 0b001};
            case '5' -> new int[]{0b111, 0b100, 0b111, 0b001, 0b111};
            case '6' -> new int[]{0b111, 0b100, 0b111, 0b101, 0b111};
            case '7' -> new int[]{0b111, 0b001, 0b001, 0b001, 0b001};
            case '8' -> new int[]{0b111, 0b101, 0b111, 0b101, 0b111};
            case '9' -> new int[]{0b111, 0b101, 0b111, 0b001, 0b111};
            case '/' -> new int[]{0b001, 0b001, 0b010, 0b100, 0b100};
            case 'P' -> new int[]{0b110, 0b101, 0b110, 0b100, 0b100};
            case 'V' -> new int[]{0b101, 0b101, 0b101, 0b101, 0b010};
            case 'A' -> new int[]{0b010, 0b101, 0b111, 0b101, 0b101};
            case 'B' -> new int[]{0b110, 0b101, 0b110, 0b101, 0b110};
            case 'C' -> new int[]{0b011, 0b100, 0b100, 0b100, 0b011};
            case 'D' -> new int[]{0b110, 0b101, 0b101, 0b101, 0b110};
            case 'E' -> new int[]{0b111, 0b100, 0b110, 0b100, 0b111};
            case 'F' -> new int[]{0b111, 0b100, 0b110, 0b100, 0b100};
            case 'G' -> new int[]{0b011, 0b100, 0b101, 0b101, 0b011};
            case 'H' -> new int[]{0b101, 0b101, 0b111, 0b101, 0b101};
            case 'I' -> new int[]{0b111, 0b010, 0b010, 0b010, 0b111};
            case 'J' -> new int[]{0b001, 0b001, 0b001, 0b101, 0b010};
            case 'K' -> new int[]{0b101, 0b101, 0b110, 0b101, 0b101};
            case 'L' -> new int[]{0b100, 0b100, 0b100, 0b100, 0b111};
            case 'M' -> new int[]{0b101, 0b111, 0b111, 0b101, 0b101};
            case 'N' -> new int[]{0b110, 0b101, 0b101, 0b101, 0b101};
            case 'O' -> new int[]{0b010, 0b101, 0b101, 0b101, 0b010};
            case 'Q' -> new int[]{0b010, 0b101, 0b101, 0b110, 0b011};
            case 'R' -> new int[]{0b110, 0b101, 0b110, 0b101, 0b101};
            case 'S' -> new int[]{0b011, 0b100, 0b010, 0b001, 0b110};
            case 'T' -> new int[]{0b111, 0b010, 0b010, 0b010, 0b010};
            case 'U' -> new int[]{0b101, 0b101, 0b101, 0b101, 0b111};
            case 'W' -> new int[]{0b101, 0b101, 0b111, 0b111, 0b101};
            case 'X' -> new int[]{0b101, 0b101, 0b010, 0b101, 0b101};
            case 'Y' -> new int[]{0b101, 0b101, 0b010, 0b010, 0b010};
            case 'Z' -> new int[]{0b111, 0b001, 0b010, 0b100, 0b111};
            default -> new int[]{0, 0, 0, 0, 0};
        };
    }
}
