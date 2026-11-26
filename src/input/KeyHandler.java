package input;

import math.Vector2D;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Classe qui gère la touche pressée
 */
public class KeyHandler implements KeyListener {
    // volatile : écrits par le thread Swing, lus par le thread du jeu
    private volatile boolean up;
    private volatile boolean down;
    private volatile boolean left;
    private volatile boolean right;
    private volatile boolean afficherFps;
    private volatile boolean interagir;
    private volatile boolean inventaireOuvert;
    private volatile boolean menuOuvert;
    private volatile boolean carteOuverte;
    // Entrée maintenue : valide l'option choisie dans le menu de pause
    private volatile boolean valider;
    // Comme pour I : la répétition automatique de M maintenue ne doit pas ouvrir et fermer le menu en boucle
    private boolean mEnfoncee;
    // Comme pour F3 : la répétition automatique de I maintenue ne doit pas ouvrir et fermer en boucle
    private boolean iEnfoncee;
    // Idem pour C : la carte ne doit pas s'ouvrir et se fermer en boucle
    private boolean cEnfoncee;
    // Évite que la répétition automatique de F3 maintenue n'inverse l'affichage en boucle
    private boolean f3Enfoncee;

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_Z) {
            this.up = true;
        }
        if (code == KeyEvent.VK_S) {
            this.down = true;
        }
        if (code == KeyEvent.VK_Q) {
            this.left = true;
        }
        if (code == KeyEvent.VK_D) {
            this.right = true;
        }
        if (code == KeyEvent.VK_E) {
            this.interagir = true;
        }
        if (code == KeyEvent.VK_ENTER) {
            this.valider = true;
        }
        // Le menu de pause passe devant l'inventaire : I est ignorée tant qu'il est ouvert
        if (code == KeyEvent.VK_I && !this.iEnfoncee) {
            this.iEnfoncee = true;
            if (!this.menuOuvert) {
                this.inventaireOuvert = !this.inventaireOuvert;
                this.carteOuverte = false;
            }
        }
        // Comme I : C est ignorée sous le menu de pause, et la carte remplace l'inventaire
        if (code == KeyEvent.VK_C && !this.cEnfoncee) {
            this.cEnfoncee = true;
            if (!this.menuOuvert) {
                this.carteOuverte = !this.carteOuverte;
                this.inventaireOuvert = false;
            }
        }
        if (code == KeyEvent.VK_M && !this.mEnfoncee) {
            this.mEnfoncee = true;
            this.menuOuvert = !this.menuOuvert;
            this.inventaireOuvert = false;
            this.carteOuverte = false;
        }
        if (code == KeyEvent.VK_ESCAPE) {
            this.inventaireOuvert = false;
            this.menuOuvert = false;
            this.carteOuverte = false;
        }
        if (code == KeyEvent.VK_F3 && !this.f3Enfoncee) {
            this.f3Enfoncee = true;
            this.afficherFps = !this.afficherFps;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_Z) {
            this.up = false;
        }
        if (code == KeyEvent.VK_S) {
            this.down = false;
        }
        if (code == KeyEvent.VK_Q) {
            this.left = false;
        }
        if (code == KeyEvent.VK_D) {
            this.right = false;
        }
        if (code == KeyEvent.VK_E) {
            this.interagir = false;
        }
        if (code == KeyEvent.VK_ENTER) {
            this.valider = false;
        }
        if (code == KeyEvent.VK_I) {
            this.iEnfoncee = false;
        }
        if (code == KeyEvent.VK_C) {
            this.cEnfoncee = false;
        }
        if (code == KeyEvent.VK_M) {
            this.mEnfoncee = false;
        }
        if (code == KeyEvent.VK_F3) {
            this.f3Enfoncee = false;
        }
    }

    /**
     * Indique si la touche d'interaction (E) est maintenue
     * @return true tant que E est enfoncée
     */
    public boolean isInteragir() {
        return interagir;
    }

    /**
     * Indique si la fenêtre d'inventaire est ouverte (bascule avec I, fermée par Échap)
     * @return true si l'inventaire est affiché
     */
    public boolean isInventaireOuvert() {
        return inventaireOuvert;
    }

    /**
     * Indique si le menu de pause est ouvert (bascule avec M, fermé par Échap)
     * @return true si le menu est affiché
     */
    public boolean isMenuOuvert() {
        return menuOuvert;
    }

    /**
     * Indique si la carte est ouverte (bascule avec C, fermée par Échap)
     * @return true si la carte est affichée
     */
    public boolean isCarteOuverte() {
        return carteOuverte;
    }

    /**
     * Ferme le menu de pause (option « Reprendre »)
     */
    public void fermerMenu() {
        this.menuOuvert = false;
    }

    /**
     * Ferme le menu de pause, l'inventaire et la carte (ex. ouverts par M, I ou C depuis le menu principal)
     */
    public void fermerFenetres() {
        this.menuOuvert = false;
        this.inventaireOuvert = false;
        this.carteOuverte = false;
    }

    /**
     * Indique si la touche de validation (Entrée) est maintenue
     * @return true tant qu'Entrée est enfoncée
     */
    public boolean isValider() {
        return valider;
    }

    /**
     * Inverse l'affichage du compteur de FPS (comme F3, depuis le menu de pause)
     */
    public void basculerAfficherFps() {
        this.afficherFps = !this.afficherFps;
    }

    /**
     * Indique si le compteur de FPS doit être affiché (bascule avec F3)
     * @return true si le compteur est visible
     */
    public boolean isAfficherFps() {
        return afficherFps;
    }

    /**
     * Calcule et renvoie le vecteur de direction issu des touches pressées
     * @return un Vector2D représentant la direction voulue
     */
    public Vector2D getDirection() {
        double dx = getRight() - getLeft();
        double dy = getDown() - getUp();
        return new Vector2D(dx, dy);
    }

    /**
     * Renvoie l'état de la touche montée
     * @return 1 si pressée, sinon 0
     */
    public int getUp() {
        return up ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche bas
     * @return 1 si pressée, sinon 0
     */
    public int getDown() {
        return down ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche gauche
     * @return 1 si pressée, sinon 0
     */
    public int getLeft() {
        return left ? 1 : 0;
    }

    /**
     * Renvoie l'état de la touche droite
     * @return 1 si pressée, sinon 0
     */
    public int getRight() {
        return right ? 1 : 0;
    }
}