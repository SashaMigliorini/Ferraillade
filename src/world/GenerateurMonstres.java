package world;

import algoparcour.ChampDeDistances;
import algoparcour.ChampDeDistancesBloc;
import entity.AraigneeGeante;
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
    // Distance minimale (en pas de bloc) entre l'araignée géante et le joueur au départ
    private static final int DISTANCE_MIN_ARAIGNEE = 15;

    private GenerateurMonstres() {}

    /**
     * Niveau des ennemis qui apparaissent : le niveau effectif du joueur à ce moment, gardé ensuite
     * (comme les armes, un ennemi ne monte pas de niveau avec le joueur)
     * @param player le joueur
     * @return le niveau à donner aux ennemis
     */
    private static int niveauEnnemis(Player player) {
        return player.getProgression().getNiveauEffectif();
    }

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
     * Place l'araignée géante, au niveau effectif du joueur, sur un bloc de cases libres choisi au hasard, à au moins DISTANCE_MIN_ARAIGNEE pas
     * du joueur et relié à lui par des passages assez larges pour elle
     * @param graphe le graphe de la carte (les coffres doivent déjà y être bloqués)
     * @param champ le champ de distances des monstres, déjà calculé depuis la case du joueur
     * @param occupation la grille des cases réservées
     * @param player le joueur à poursuivre
     * @param random la source de hasard
     * @return l'araignée, ou null si la carte n'a aucun emplacement assez grand
     */
    public static AraigneeGeante placerAraignee(Graphe graphe, ChampDeDistances champ, GrilleOccupation occupation,
                                                Player player, Random random) {
        ChampDeDistancesBloc champBloc = new ChampDeDistancesBloc(graphe, AraigneeGeante.TAILLE_CASES);
        champBloc.calculer(champ.getSource());
        List<Sommet> candidats = new ArrayList<>();
        for (Sommet sommet : graphe.getSommetsTraversables()) {
            int distance = champBloc.distance(sommet.getCoordonnees().ligne(), sommet.getCoordonnees().colonne());
            if (distance >= DISTANCE_MIN_ARAIGNEE && distance != ChampDeDistancesBloc.INACCESSIBLE) {
                candidats.add(sommet);
            }
        }
        if (candidats.isEmpty()) {
            return null;
        }
        // Placée avant les monstres : toutes les cases sont encore libres
        Sommet ancre = candidats.get(random.nextInt(candidats.size()));
        return new AraigneeGeante(niveauEnnemis(player), ancre, graphe, champ, champBloc, occupation, player);
    }

    /**
     * Crée un monstre par type demandé, au niveau effectif du joueur, chacun sur une case libre différente choisie au hasard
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
            monstres.add(new Monstre(types.get(monstres.size()), niveauEnnemis(player), sommet, champ, occupation, player));
        }
        return monstres;
    }
}
