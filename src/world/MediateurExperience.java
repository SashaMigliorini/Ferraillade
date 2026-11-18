package world;

import entity.Entity;
import entity.Player;

/**
 * Médiateur entre les ennemis tués et le joueur : il lit l'expérience que rapporte l'ennemi
 * et la transmet au joueur. Ni l'ennemi ni le joueur ne se connaissent pour l'expérience.
 */
public class MediateurExperience {
    private final Player player;

    /**
     * @param player le joueur qui reçoit l'expérience
     */
    public MediateurExperience(Player player) {
        this.player = player;
    }

    /**
     * Donne au joueur l'expérience d'un ennemi tué, réduite si l'ennemi est de plus bas niveau que lui. À appeler une seule fois par ennemi, quand il quitte le monde.
     * Le joueur lui-même ne rapporte rien.
     * @param tuee l'entité tuée
     */
    public void recompenser(Entity tuee) {
        if (tuee == player) {
            return;
        }
        // XP = xpBase × archétype × niveau^1,8 (fourni par l'ennemi) × pénalité d'écart de niveau
        long experience = Math.round(tuee.getExperienceDonnee()
                * player.getProgression().getPenaliteEcartNiveau(tuee.getNiveau()));
        if (experience > 0) {
            player.gagnerExperience(experience);
        }
    }
}
