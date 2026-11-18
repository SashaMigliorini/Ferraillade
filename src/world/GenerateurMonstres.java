package world;

import algoparcour.ChampDeDistances;
import entity.Monstre;
import entity.Player;
import entity.TypeMonstre;
import graphe.Graphe;
import graphe.Sommet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Place les monstres sur des cases libres, loin du joueur et capables de l'atteindre
 */
public final class GenerateurMonstres {
    // Distance minimale (en cases à parcourir) entre un monstre et le joueur au départ
    private static final int DISTANCE_MIN = 12;

    private GenerateurMonstres() {}

    /**
     * Tire au hasard l'espèce de chaque monstre, toutes les espèces ayant la même chance
     * @param nombre le nombre de monstres voulus
     * @param random la source de hasard
     * @return une espèce par monstre
     */
    public static List<TypeMonstre> typesAleatoires(int nombre, Random random) {
        TypeMonstre[] especes = TypeMonstre.values();
        List<TypeMonstre> types = new ArrayList<>(nombre);
        for (int i = 0; i < nombre; i++) {
            types.add(especes[random.nextInt(especes.length)]);
        }
        return types;
    }

    /**
     * Crée un monstre par type demandé, chacun sur une case libre différente choisie au hasard
     * parmi les cases à au moins DISTANCE_MIN cases du joueur et reliées à la sienne.
     * S'il n'y a pas assez de cases valides, seuls les premiers types sont placés.
     * @param types les espèces à faire apparaître, une entrée par monstre
     * @param graphe le graphe de la carte
     * @param champ le champ de distances, déjà calculé depuis la case du joueur
     * @param occupation la grille des cases réservées
     * @param player le joueur à poursuivre
     * @param random la source de hasard
     * @return les monstres créés
     */
    public static List<Monstre> generer(List<TypeMonstre> types, Graphe graphe, ChampDeDistances champ,
                                        GrilleOccupation occupation, Player player, Random random) {
        List<Sommet> candidats = new ArrayList<>(graphe.getSommetsTraversables());
        Collections.shuffle(candidats, random);

        List<Monstre> monstres = new ArrayList<>(types.size());
        for (Sommet sommet : candidats) {
            if (monstres.size() == types.size()) {
                break;
            }
            int distance = champ.distance(sommet);
            // INACCESSIBLE est la plus grande valeur possible : on l'exclut à part
            if (distance < DISTANCE_MIN || distance == ChampDeDistances.INACCESSIBLE || !occupation.estLibre(sommet, null)) {
                continue;
            }
            // Le constructeur du monstre réserve sa case de départ
            monstres.add(new Monstre(types.get(monstres.size()), sommet, champ, occupation, player));
        }
        return monstres;
    }
}
