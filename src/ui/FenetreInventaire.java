package ui;

import asset.AssetManager;
import input.MouseHandler;
import inventaire.Bouclier;
import inventaire.Equipement;
import inventaire.Inventaire;
import inventaire.Inventaire.Emplacement;
import inventaire.Inventaire.Zone;
import main.GamePanel;
import weapon.Weapon;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fenêtre de gestion du butin, centrée à l'écran : 3 cases d'armes portées, 1 case de bouclier
 * et un sac de 10 cases. Les objets se déplacent à la souris en glisser-déposer
 * (un dépôt sur une case occupée échange les deux objets). Chaque case prend la couleur
 * de la rareté de son objet, et le survol d'un objet affiche ses caractéristiques.
 * Un encadré à droite présente l'arme en cours : un clic sur une arme portée la choisit,
 * et une arme passée du sac à l'équipement devient l'arme en cours.
 */
public class FenetreInventaire {
    private static final int P = GamePanel.SCALE;
    private static final int TAILLE_CASE = 32 * P;
    private static final int TAILLE_IMAGE = 24 * P;
    private static final int ECART = 4 * P;
    private static final int MARGE = 12 * P;
    private static final int COLONNES_SAC = 5;
    // Encadré de l'arme en cours, à droite des cases
    private static final int ECART_COLONNES = 16 * P;
    private static final int LARGEUR_ENCADRE = 140 * P;
    private static final int TAILLE_GRANDE_CASE = 52 * P;
    private static final int TAILLE_GRANDE_IMAGE = 48 * P;
    private static final int TAILLE_REPERE = 5 * P;
    private static final int TEXTE_TITRE = 3 * P;
    private static final int TEXTE_LIBELLE = 2 * P;
    private static final int TEXTE_PETIT = P;

    private static final Color VOILE = new Color(0, 0, 0, 140);
    private static final Color FOND_CASE = new Color(0x14, 0x0e, 0x0b);
    private static final Color BORD_CASE = new Color(0x5a, 0x48, 0x38);
    // Doré, pour ne pas se confondre avec le blanc de la rareté commune
    private static final Color SURVOL_VALIDE = new Color(0xf5, 0xd0, 0x8a);
    private static final Color SURVOL_INVALIDE = new Color(0xe0, 0x30, 0x30);
    // Opacité du fond coloré d'une case selon la rareté de son objet
    private static final int OPACITE_RARETE = 70;
    // Repère de l'arme en cours dans sa case
    private static final Color REPERE = new Color(0xf5, 0xd0, 0x8a);

    private static final String TITRE = "INVENTAIRE";
    private static final String AIDE = "CLIC SUR UNE ARME POUR LA CHOISIR    GLISSER POUR DEPLACER    I POUR FERMER";
    private static final String LIBELLE_ENCADRE = "ARME EN COURS";

    private final Inventaire inventaire;
    // Rectangle à l'écran de chaque case, dans l'ordre de dessin
    private final Map<Emplacement, Rectangle> cases = new LinkedHashMap<>();
    private final Rectangle panneau;
    private final Rectangle encadre;
    private final int titreY;
    private final int libelleHautY;
    private final int libelleSacY;
    private final int aideY;

    // Case de l'objet en cours de glisser-déposer, null si aucun
    private Emplacement tenu;
    // Case sous le curseur, null si aucune
    private Emplacement survol;
    private int sourisX;
    private int sourisY;
    // État du clic à l'image précédente, pour détecter l'appui et le relâchement
    private boolean clicPrecedent;

    /**
     * Calcule une fois pour toutes la disposition de la fenêtre au centre de l'écran
     * @param inventaire l'inventaire affiché et modifié par la fenêtre
     */
    public FenetreInventaire(Inventaire inventaire) {
        this.inventaire = inventaire;
        int largeurCases = COLONNES_SAC * TAILLE_CASE + (COLONNES_SAC - 1) * ECART;
        int largeur = 2 * MARGE + largeurCases + ECART_COLONNES + LARGEUR_ENCADRE;
        int lignesSac = (Inventaire.NB_SAC + COLONNES_SAC - 1) / COLONNES_SAC;

        // Positions verticales relatives au haut du panneau
        int titre = MARGE;
        int libelleHaut = titre + PolicePixel.hauteur(TEXTE_TITRE) + 8 * P;
        int casesHaut = libelleHaut + PolicePixel.hauteur(TEXTE_LIBELLE) + 3 * P;
        int libelleSac = casesHaut + TAILLE_CASE + 8 * P;
        int casesSac = libelleSac + PolicePixel.hauteur(TEXTE_LIBELLE) + 3 * P;
        int basSac = casesSac + lignesSac * TAILLE_CASE + (lignesSac - 1) * ECART;
        int aide = basSac + 6 * P;
        int hauteur = aide + PolicePixel.hauteur(TEXTE_PETIT) + MARGE;

        int x = (GamePanel.SCREEN_WIDTH - largeur) / 2;
        int y = (GamePanel.SCREEN_HEIGHT - hauteur) / 2;
        this.panneau = new Rectangle(x, y, largeur, hauteur);
        this.titreY = y + titre;
        this.libelleHautY = y + libelleHaut;
        this.libelleSacY = y + libelleSac;
        this.aideY = y + aide;
        // L'encadré va du haut des cases d'armes au bas du sac
        this.encadre = new Rectangle(x + MARGE + largeurCases + ECART_COLONNES, y + casesHaut,
                LARGEUR_ENCADRE, basSac - casesHaut);

        for (int i = 0; i < Inventaire.NB_ARMES; i++) {
            cases.put(new Emplacement(Zone.ARMES, i),
                    new Rectangle(x + MARGE + i * (TAILLE_CASE + ECART), y + casesHaut, TAILLE_CASE, TAILLE_CASE));
        }
        // Le bouclier est aligné sur le bord droit du sac
        cases.put(new Emplacement(Zone.BOUCLIER, 0),
                new Rectangle(x + MARGE + largeurCases - TAILLE_CASE, y + casesHaut, TAILLE_CASE, TAILLE_CASE));
        for (int i = 0; i < Inventaire.NB_SAC; i++) {
            int colonne = i % COLONNES_SAC;
            int ligne = i / COLONNES_SAC;
            cases.put(new Emplacement(Zone.SAC, i), new Rectangle(
                    x + MARGE + colonne * (TAILLE_CASE + ECART),
                    y + casesSac + ligne * (TAILLE_CASE + ECART),
                    TAILLE_CASE, TAILLE_CASE));
        }
    }

    /**
     * Gère la souris : un appui sur un objet le prend, le relâchement le dépose sur la case visée
     * (ou le remet à sa place si la case ne l'accepte pas). Relâché sur sa propre case, c'est un simple clic :
     * une arme portée devient l'arme en cours. Fenêtre fermée, un objet tenu est lâché.
     * @param ouverte true si la fenêtre est affichée
     * @param souris l'état de la souris, en coordonnées écran
     */
    public void update(boolean ouverte, MouseHandler souris) {
        boolean clic = souris.isClicGauche();
        if (!ouverte) {
            this.tenu = null;
            this.clicPrecedent = clic;
            return;
        }
        this.sourisX = souris.getX();
        this.sourisY = souris.getY();
        this.survol = emplacementSous(this.sourisX, this.sourisY);
        if (clic && !this.clicPrecedent) {
            if (this.survol != null && this.inventaire.get(this.survol) != null) {
                this.tenu = this.survol;
            }
        } else if (!clic && this.clicPrecedent && this.tenu != null) {
            if (this.tenu.equals(this.survol)) {
                this.inventaire.choisirArme(this.tenu);
            } else if (this.survol != null) {
                this.inventaire.deplacer(this.tenu, this.survol);
            }
            this.tenu = null;
        }
        this.clicPrecedent = clic;
    }

    /**
     * Case située sous un point de l'écran
     * @param x abscisse écran
     * @param y ordonnée écran
     * @return l'emplacement, ou null hors des cases
     */
    private Emplacement emplacementSous(int x, int y) {
        for (Map.Entry<Emplacement, Rectangle> entree : cases.entrySet()) {
            if (entree.getValue().contains(x, y)) {
                return entree.getKey();
            }
        }
        return null;
    }

    /**
     * Dessine la fenêtre par-dessus le jeu, en coordonnées écran
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        g2.setColor(VOILE);
        g2.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
        Hud.dessinerPanneau(g2, panneau.x, panneau.y, panneau.width, panneau.height);

        PolicePixel.dessiner(g2, TITRE,
                panneau.x + (panneau.width - PolicePixel.largeur(TITRE, TEXTE_TITRE)) / 2, titreY, TEXTE_TITRE);
        int gauche = panneau.x + MARGE;
        int droite = encadre.x - ECART_COLONNES;
        PolicePixel.dessiner(g2, "ARMES", gauche, libelleHautY, TEXTE_LIBELLE);
        PolicePixel.dessiner(g2, "BOUCLIER", droite - PolicePixel.largeur("BOUCLIER", TEXTE_LIBELLE),
                libelleHautY, TEXTE_LIBELLE);
        PolicePixel.dessiner(g2, "SAC", gauche, libelleSacY, TEXTE_LIBELLE);
        PolicePixel.dessiner(g2, LIBELLE_ENCADRE,
                encadre.x + (encadre.width - PolicePixel.largeur(LIBELLE_ENCADRE, TEXTE_LIBELLE)) / 2,
                libelleHautY, TEXTE_LIBELLE);
        PolicePixel.dessiner(g2, AIDE,
                panneau.x + (panneau.width - PolicePixel.largeur(AIDE, TEXTE_PETIT)) / 2, aideY, TEXTE_PETIT,
                BORD_CASE.brighter());

        for (Map.Entry<Emplacement, Rectangle> entree : cases.entrySet()) {
            Emplacement emplacement = entree.getKey();
            // L'objet tenu suit le curseur : sa case paraît vide pendant le glisser-déposer
            Equipement objet = emplacement.equals(tenu) ? null : inventaire.get(emplacement);
            dessinerCase(g2, entree.getValue(), objet, couleurSurvol(emplacement));
            if (objet != null && objet == inventaire.getArmeCourante()) {
                dessinerRepere(g2, entree.getValue());
            }
        }
        dessinerEncadre(g2);

        if (tenu != null) {
            dessinerImage(g2, inventaire.get(tenu), sourisX - TAILLE_IMAGE / 2, sourisY - TAILLE_IMAGE / 2);
        } else if (survol != null && inventaire.get(survol) != null) {
            dessinerInfobulle(g2, inventaire.get(survol));
        }
    }

    /**
     * Couleur du contour de survol d'une case : doré si l'objet tenu peut y aller, rouge sinon
     * @param emplacement la case
     * @return la couleur, ou null si la case n'est pas survolée
     */
    private Color couleurSurvol(Emplacement emplacement) {
        if (!emplacement.equals(survol)) {
            return null;
        }
        if (tenu == null) {
            return inventaire.get(emplacement) == null ? null : SURVOL_VALIDE;
        }
        return emplacement.equals(tenu) || inventaire.peutDeplacer(tenu, emplacement) ? SURVOL_VALIDE : SURVOL_INVALIDE;
    }

    /**
     * Dessine une case : fond sombre teinté et contour aux couleurs de la rareté de l'objet, puis son sprite
     * @param g2 le contexte graphique 2D
     * @param zone le rectangle de la case
     * @param objet l'objet à dessiner, null pour une case vide
     * @param survol la couleur du contour de survol, null si aucun
     */
    private static void dessinerCase(Graphics2D g2, Rectangle zone, Equipement objet, Color survol) {
        Color bord = objet == null ? BORD_CASE : objet.getRarete().getCouleur();
        g2.setColor(survol != null ? survol : bord);
        g2.fillRect(zone.x, zone.y, zone.width, zone.height);
        g2.setColor(FOND_CASE);
        g2.fillRect(zone.x + P, zone.y + P, zone.width - 2 * P, zone.height - 2 * P);
        if (objet == null) {
            return;
        }
        Color couleur = objet.getRarete().getCouleur();
        g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), OPACITE_RARETE));
        g2.fillRect(zone.x + P, zone.y + P, zone.width - 2 * P, zone.height - 2 * P);
        dessinerImage(g2, objet, zone.x + (zone.width - TAILLE_IMAGE) / 2, zone.y + (zone.height - TAILLE_IMAGE) / 2);
    }

    /**
     * Dessine le sprite d'un objet à la taille TAILLE_IMAGE
     * @param g2 le contexte graphique 2D
     * @param objet l'objet
     * @param x abscisse du coin haut-gauche
     * @param y ordonnée du coin haut-gauche
     */
    private static void dessinerImage(Graphics2D g2, Equipement objet, int x, int y) {
        g2.drawImage(AssetManager.getImage(objet.getCheminImage(), TAILLE_IMAGE, TAILLE_IMAGE), x, y, null);
    }

    /**
     * Dessine, à côté du curseur, le nom de l'objet aux couleurs de sa rareté, sa rareté (et son effet)
     * puis ses caractéristiques. L'infobulle reste entièrement à l'écran.
     * @param g2 le contexte graphique 2D
     * @param objet l'objet survolé
     */
    private void dessinerInfobulle(Graphics2D g2, Equipement objet) {
        Color couleur = objet.getRarete().getCouleur();
        String nom = objet.getNom().toUpperCase();
        List<String> lignes = caracteristiques(objet);

        int bord = 3 * P;
        int ecartLignes = 3 * P;
        int largeurTexte = PolicePixel.largeur(nom, TEXTE_LIBELLE);
        for (String ligne : lignes) {
            largeurTexte = Math.max(largeurTexte, PolicePixel.largeur(ligne, TEXTE_PETIT));
        }
        int largeur = largeurTexte + 2 * (bord + 3 * P);
        int hauteur = 2 * (bord + 3 * P) + PolicePixel.hauteur(TEXTE_LIBELLE)
                + lignes.size() * (ecartLignes + PolicePixel.hauteur(TEXTE_PETIT));
        int x = Math.min(sourisX + 8 * P, GamePanel.SCREEN_WIDTH - largeur);
        int y = Math.min(sourisY + 8 * P, GamePanel.SCREEN_HEIGHT - hauteur);
        Hud.dessinerPanneau(g2, x, y, largeur, hauteur);

        int texteX = x + bord + 3 * P;
        int texteY = y + bord + 3 * P;
        PolicePixel.dessiner(g2, nom, texteX, texteY, TEXTE_LIBELLE, couleur);
        texteY += PolicePixel.hauteur(TEXTE_LIBELLE);
        for (String ligne : lignes) {
            texteY += ecartLignes;
            PolicePixel.dessiner(g2, ligne, texteX, texteY, TEXTE_PETIT, ligne == lignes.getFirst() ? couleur : Color.WHITE);
            texteY += PolicePixel.hauteur(TEXTE_PETIT);
        }
    }

    /**
     * Lignes de description d'un objet : sa rareté (et son effet), puis ses caractéristiques
     * @param objet l'objet décrit
     * @return les lignes, la première étant la rareté
     */
    private static List<String> caracteristiques(Equipement objet) {
        List<String> lignes = new ArrayList<>();
        switch (objet) {
            case Weapon arme -> {
                lignes.add(arme.getRarete().getNom().toUpperCase()
                        + (arme.getNomEffet() == null ? "" : "  " + arme.getNomEffet().toUpperCase()));
                lignes.add("NIVEAU " + arme.getNiveau());
                lignes.add("DEGATS " + arme.getDegats());
                // 3600 images par minute à 60 images/s
                lignes.add("CADENCE " + Math.round(3600.0 / arme.getDelaiTir()) + " TIRS PAR MIN");
                lignes.add("PORTEE " + Math.round(arme.getPortee() / GamePanel.TILE_SIZE) + " CASES");
            }
            case Bouclier bouclier -> {
                lignes.add(bouclier.getRarete().getNom().toUpperCase());
                lignes.add("CAPACITE " + bouclier.getCapacite());
                if (bouclier.aUneExplosion()) {
                    lignes.add("EXPLOSION");
                }
            }
            default -> lignes.add(objet.getRarete().getNom().toUpperCase());
        }
        return lignes;
    }

    /**
     * Dessine un petit repère doré dans le coin haut-gauche d'une case (arme en cours)
     * @param g2 le contexte graphique 2D
     * @param zone le rectangle de la case
     */
    private static void dessinerRepere(Graphics2D g2, Rectangle zone) {
        int x = zone.x + 2 * P;
        int y = zone.y + 2 * P;
        g2.setColor(Color.BLACK);
        g2.fillRect(x, y, TAILLE_REPERE, TAILLE_REPERE);
        g2.setColor(REPERE);
        g2.fillRect(x + P, y + P, TAILLE_REPERE - 2 * P, TAILLE_REPERE - 2 * P);
    }

    /**
     * Dessine l'encadré de l'arme en cours : grande case aux couleurs de sa rareté,
     * puis son nom et ses caractéristiques, centrés. Sans arme portée, l'encadré l'indique.
     * @param g2 le contexte graphique 2D
     */
    private void dessinerEncadre(Graphics2D g2) {
        g2.setColor(BORD_CASE);
        g2.fillRect(encadre.x, encadre.y, encadre.width, encadre.height);
        g2.setColor(FOND_CASE);
        g2.fillRect(encadre.x + P, encadre.y + P, encadre.width - 2 * P, encadre.height - 2 * P);

        int centreX = encadre.x + encadre.width / 2;
        Weapon arme = inventaire.getArmeCourante();
        if (arme == null) {
            String vide = "AUCUNE ARME";
            PolicePixel.dessiner(g2, vide, centreX - PolicePixel.largeur(vide, TEXTE_LIBELLE) / 2,
                    encadre.y + (encadre.height - PolicePixel.hauteur(TEXTE_LIBELLE)) / 2, TEXTE_LIBELLE, BORD_CASE.brighter());
            return;
        }

        Color couleur = arme.getRarete().getCouleur();
        int caseX = centreX - TAILLE_GRANDE_CASE / 2;
        int caseY = encadre.y + 6 * P;
        g2.setColor(couleur);
        g2.fillRect(caseX, caseY, TAILLE_GRANDE_CASE, TAILLE_GRANDE_CASE);
        g2.setColor(FOND_CASE);
        g2.fillRect(caseX + P, caseY + P, TAILLE_GRANDE_CASE - 2 * P, TAILLE_GRANDE_CASE - 2 * P);
        g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), OPACITE_RARETE));
        g2.fillRect(caseX + P, caseY + P, TAILLE_GRANDE_CASE - 2 * P, TAILLE_GRANDE_CASE - 2 * P);
        g2.drawImage(AssetManager.getImage(arme.getCheminImage(), TAILLE_GRANDE_IMAGE, TAILLE_GRANDE_IMAGE),
                centreX - TAILLE_GRANDE_IMAGE / 2, caseY + (TAILLE_GRANDE_CASE - TAILLE_GRANDE_IMAGE) / 2, null);

        String nom = arme.getNom().toUpperCase();
        int texteY = caseY + TAILLE_GRANDE_CASE + 6 * P;
        PolicePixel.dessiner(g2, nom, centreX - PolicePixel.largeur(nom, TEXTE_LIBELLE) / 2, texteY, TEXTE_LIBELLE, couleur);
        texteY += PolicePixel.hauteur(TEXTE_LIBELLE);
        List<String> lignes = caracteristiques(arme);
        for (String ligne : lignes) {
            texteY += 4 * P;
            PolicePixel.dessiner(g2, ligne, centreX - PolicePixel.largeur(ligne, TEXTE_PETIT) / 2, texteY, TEXTE_PETIT,
                    ligne == lignes.getFirst() ? couleur : Color.WHITE);
            texteY += PolicePixel.hauteur(TEXTE_PETIT);
        }
    }
}
