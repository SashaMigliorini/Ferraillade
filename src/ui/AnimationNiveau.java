package ui;

import entity.Progression;
import main.GamePanel;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Célébration de montée de niveau : flash, rayons arc-en-ciel, ondes de choc et gerbe de confettis au centre
 * de l'écran, avec "NEXT LEVEL" en grandes lettres multicolores ondulantes en haut de l'écran pendant 2 secondes.
 * Se déclenche seule en surveillant le niveau réel de la progression du joueur.
 */
public class AnimationNiveau {
    private static final String TEXTE = "NEXT LEVEL";
    // Durées en images (60 par seconde)
    private static final int DUREE = 2 * 60;
    private static final int DUREE_FLASH = 12;
    private static final int DUREE_RAYONS = 45;
    private static final int DUREE_ONDE = 30;
    private static final int DUREE_APPARITION_TEXTE = 14;
    private static final int DUREE_DISPARITION_TEXTE = 20;
    private static final int NOMBRE_ONDES = 3;
    private static final int ECART_ONDES = 5;
    private static final int NOMBRE_RAYONS = 16;
    private static final int NOMBRE_PARTICULES = 160;
    // Ralentissement des particules à chaque image
    private static final double FROTTEMENT = 0.95;
    private static final double GRAVITE = 0.12;
    private static final int TAILLE_TEXTE = 11;

    /**
     * Confetti carré ou étincelle en croix, en coordonnées écran
     */
    private static final class Particule {
        double x;
        double y;
        double vx;
        double vy;
        int age;
        final int duree;
        final int taille;
        final float teinte;
        final boolean etincelle;

        Particule(double x, double y, double vx, double vy, int duree, int taille, float teinte, boolean etincelle) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.duree = duree;
            this.taille = taille;
            this.teinte = teinte;
            this.etincelle = etincelle;
        }
    }

    private final Progression progression;
    private final List<Particule> particules = new ArrayList<>();
    private int niveauConnu;
    // Âge de l'animation en images ; DUREE ou plus = inactive
    private int age = DUREE;
    // Teinte de départ tirée à chaque déclenchement pour varier les couleurs
    private float teinteDepart;

    /**
     * @param progression la progression du joueur, dont le niveau est surveillé à chaque mise à jour
     */
    public AnimationNiveau(Progression progression) {
        this.progression = progression;
        this.niveauConnu = progression.getNiveau();
    }

    /**
     * Lance l'animation si le niveau a augmenté depuis la dernière image, puis fait avancer l'explosion
     */
    public void update() {
        int niveau = progression.getNiveau();
        if (niveau > niveauConnu) {
            declencher();
        }
        niveauConnu = niveau;

        if (age < DUREE) {
            age++;
            // Quelques étincelles autour du texte tant qu'il est affiché
            if (age % 3 == 0 && age < DUREE - DUREE_DISPARITION_TEXTE) {
                ajouterEtincelleTexte();
            }
        }
        for (Particule particule : particules) {
            particule.x += particule.vx;
            particule.y += particule.vy;
            particule.vx *= FROTTEMENT;
            particule.vy = particule.vy * FROTTEMENT + GRAVITE;
            particule.age++;
        }
        particules.removeIf(particule -> particule.age >= particule.duree);
    }

    /**
     * Relance l'animation depuis le début et projette une gerbe de particules depuis le centre de l'écran
     */
    public void declencher() {
        ThreadLocalRandom aleatoire = ThreadLocalRandom.current();
        age = 0;
        teinteDepart = aleatoire.nextFloat();
        int p = GamePanel.SCALE;
        double centreX = GamePanel.SCREEN_WIDTH / 2.0;
        double centreY = GamePanel.SCREEN_HEIGHT / 2.0;
        for (int i = 0; i < NOMBRE_PARTICULES; i++) {
            double angle = aleatoire.nextDouble(2 * Math.PI);
            double vitesse = aleatoire.nextDouble(5, 22);
            particules.add(new Particule(centreX, centreY, Math.cos(angle) * vitesse, Math.sin(angle) * vitesse,
                    aleatoire.nextInt(40, 75), aleatoire.nextInt(2, 6) * p, aleatoire.nextFloat(),
                    aleatoire.nextInt(4) == 0));
        }
    }

    /**
     * Dessine l'explosion puis le texte par-dessus. Doit être appelée en coordonnées écran.
     * @param g2 le contexte graphique 2D
     */
    public void render(Graphics2D g2) {
        if (age >= DUREE && particules.isEmpty()) {
            return;
        }
        Composite compositeInitial = g2.getComposite();
        Stroke traitInitial = g2.getStroke();
        int centreX = GamePanel.SCREEN_WIDTH / 2;
        int centreY = GamePanel.SCREEN_HEIGHT / 2;

        if (age < DUREE_RAYONS) {
            dessinerRayons(g2, centreX, centreY);
        }
        dessinerOndes(g2, centreX, centreY);
        dessinerParticules(g2);
        if (age < DUREE_FLASH) {
            transparence(g2, 0.6f * (1 - (float) age / DUREE_FLASH));
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
        }
        if (age < DUREE) {
            dessinerTexte(g2);
        }

        g2.setComposite(compositeInitial);
        g2.setStroke(traitInitial);
    }

    /**
     * Rayons arc-en-ciel qui tournent autour du centre et s'estompent
     */
    private void dessinerRayons(Graphics2D g2, int centreX, int centreY) {
        double t = (double) age / DUREE_RAYONS;
        transparence(g2, (float) (0.35 * (1 - t)));
        double rayon = GamePanel.SCREEN_WIDTH;
        double rotation = age * 0.04;
        double demiLargeur = Math.PI / NOMBRE_RAYONS / 2;
        for (int i = 0; i < NOMBRE_RAYONS; i++) {
            double angle = rotation + i * 2 * Math.PI / NOMBRE_RAYONS;
            g2.setColor(Color.getHSBColor(teinteDepart + (float) i / NOMBRE_RAYONS, 0.8f, 1f));
            g2.fillPolygon(
                    new int[]{centreX,
                            centreX + (int) (Math.cos(angle - demiLargeur) * rayon),
                            centreX + (int) (Math.cos(angle + demiLargeur) * rayon)},
                    new int[]{centreY,
                            centreY + (int) (Math.sin(angle - demiLargeur) * rayon),
                            centreY + (int) (Math.sin(angle + demiLargeur) * rayon)},
                    3);
        }
    }

    /**
     * Anneaux de couleurs différentes qui s'élargissent l'un après l'autre en s'affinant
     */
    private void dessinerOndes(Graphics2D g2, int centreX, int centreY) {
        int p = GamePanel.SCALE;
        for (int i = 0; i < NOMBRE_ONDES; i++) {
            int ageOnde = age - i * ECART_ONDES;
            if (ageOnde < 0 || ageOnde >= DUREE_ONDE) {
                continue;
            }
            double t = (double) ageOnde / DUREE_ONDE;
            // Départ rapide puis ralentissement
            double avance = 1 - Math.pow(1 - t, 3);
            int rayon = (int) (avance * GamePanel.SCREEN_HEIGHT * 0.6);
            transparence(g2, (float) (1 - t));
            g2.setStroke(new BasicStroke(Math.max(p, (float) ((1 - t) * 10 * p))));
            g2.setColor(Color.getHSBColor(teinteDepart + i * 0.33f, 0.75f, 1f));
            g2.drawOval(centreX - rayon, centreY - rayon, 2 * rayon, 2 * rayon);
        }
    }

    /**
     * Confettis qui scintillent et s'estompent en fin de vie
     */
    private void dessinerParticules(Graphics2D g2) {
        for (Particule particule : particules) {
            float vie = 1 - (float) particule.age / particule.duree;
            transparence(g2, Math.min(1f, vie * 2));
            // Scintillement : la luminosité oscille d'une image à l'autre
            float luminosite = 0.85f + 0.15f * (float) Math.sin(particule.age * 0.8 + particule.teinte * 10);
            g2.setColor(Color.getHSBColor(particule.teinte, 0.85f, luminosite));
            int x = (int) particule.x;
            int y = (int) particule.y;
            int t = particule.taille;
            if (particule.etincelle) {
                g2.fillRect(x - t, y - t / 3, 2 * t, Math.max(1, 2 * t / 3));
                g2.fillRect(x - t / 3, y - t, Math.max(1, 2 * t / 3), 2 * t);
            } else {
                g2.fillRect(x - t / 2, y - t / 2, t, t);
            }
        }
    }

    /**
     * "NEXT LEVEL" centré en haut de l'écran : apparition avec rebond, lettres arc-en-ciel qui ondulent,
     * puis fondu en sortie
     */
    private void dessinerTexte(Graphics2D g2) {
        int p = GamePanel.SCALE;
        int taille = tailleTexte();
        float opacite = Math.min(1f, (float) (DUREE - age) / DUREE_DISPARITION_TEXTE);
        transparence(g2, opacite);

        int x = (GamePanel.SCREEN_WIDTH - PolicePixel.largeur(TEXTE, taille)) / 2;
        int yBase = 20 * p + (PolicePixel.hauteur(TAILLE_TEXTE) - PolicePixel.hauteur(taille)) / 2;
        for (int i = 0; i < TEXTE.length(); i++) {
            float teinte = teinteDepart + age * 0.015f + i * 0.08f;
            int vague = (int) (Math.sin(age * 0.2 + i * 0.6) * 2 * p);
            PolicePixel.dessiner(g2, String.valueOf(TEXTE.charAt(i)),
                    x + i * (PolicePixel.LARGEUR_GLYPHE + 1) * taille, yBase + vague, taille,
                    Color.getHSBColor(teinte, 0.8f, 1f));
        }
    }

    /**
     * Taille d'un pixel du texte : grossit au-delà de sa taille finale puis s'y pose (effet de rebond)
     */
    private int tailleTexte() {
        if (age >= DUREE_APPARITION_TEXTE) {
            return TAILLE_TEXTE;
        }
        double t = (double) age / DUREE_APPARITION_TEXTE;
        // Courbe "ease out back" : dépasse 1 vers la fin avant de revenir à 1
        double depassement = 2.5;
        double u = t - 1;
        double echelle = 1 + (depassement + 1) * u * u * u + depassement * u * u;
        return Math.max(1, (int) Math.round(TAILLE_TEXTE * echelle));
    }

    /**
     * Petite étincelle qui naît sur la zone du texte et retombe doucement
     */
    private void ajouterEtincelleTexte() {
        ThreadLocalRandom aleatoire = ThreadLocalRandom.current();
        int p = GamePanel.SCALE;
        int largeur = PolicePixel.largeur(TEXTE, TAILLE_TEXTE);
        double x = (GamePanel.SCREEN_WIDTH - largeur) / 2.0 + aleatoire.nextDouble(largeur);
        double y = 20 * p + aleatoire.nextDouble(PolicePixel.hauteur(TAILLE_TEXTE));
        particules.add(new Particule(x, y, aleatoire.nextDouble(-1.5, 1.5), aleatoire.nextDouble(-3, -1),
                aleatoire.nextInt(25, 45), aleatoire.nextInt(1, 3) * p, aleatoire.nextFloat(), true));
    }

    /**
     * Applique une opacité aux prochains dessins
     */
    private static void transparence(Graphics2D g2, float opacite) {
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.clamp(opacite, 0f, 1f)));
    }
}
