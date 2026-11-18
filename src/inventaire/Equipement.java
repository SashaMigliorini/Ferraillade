package inventaire;

import weapon.Rarete;

/**
 * Objet rangeable dans l'inventaire : une arme ou un bouclier
 */
public interface Equipement {
    /**
     * Getter du nom affiché
     * @return le nom de l'objet
     */
    String getNom();

    /**
     * Getter de la rareté, qui donne sa couleur à la case de l'inventaire
     * @return la rareté
     */
    Rarete getRarete();

    /**
     * Getter du chemin du sprite, pour le dessiner à n'importe quelle taille via l'AssetManager
     * @return le chemin dans les ressources (ex. "/res/weapon/...")
     */
    String getCheminImage();
}
