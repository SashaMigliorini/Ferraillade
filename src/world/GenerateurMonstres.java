package world;

import algoparcour.ChampDeDistances;
import algoparcour.ChampDeDistancesBloc;
import entity.BossGeant;
import entity.Monstre;
import entity.Player;
import entity.TypeBoss;
import entity.TypeMonstre;
import graphe.Graphe;
import graphe.Sommet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Place les monstres sur des cases libres, loin du joueur et capables de l'atteindre
 */
public final class GenerateurMonstres {
    // Distance minimale (en cases à parcourir) entre un monstre et le joueur au départ
    private static final int DISTANCE_MIN = 12;
    // Distance minimale (en pas de bloc) entre un boss et le joueur au départ
    private static final int DISTANCE_MIN_BOSS = 15;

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
     * Place un boss, au niveau effectif du joueur, sur un bloc de cases libres à au moins DISTANCE_MIN_BOSS pas
     * du joueur et relié à lui par des passages assez larges pour lui.
     * Sans case de référence, le bloc est choisi au hasard ; sinon c'est le bloc valide le plus proche de cette case.
     * @param type l'espèce du boss
     * @param graphe le graphe de la carte (les coffres doivent déjà y être bloqués)
     * @param champ le champ de distances des monstres, déjà calculé depuis la case du joueur
     * @param occupation la grille des cases réservées
     * @param player le joueur à poursuivre
     * @param pres la case près de laquelle poser le boss, ou null pour un bloc au hasard
     * @param random la source de hasard
     * @return le boss, ou null si aucun bloc ne convient
     */
    public static BossGeant placerBoss(TypeBoss type, Graphe graphe, ChampDeDistances champ, GrilleOccupation occupation,
                                       Player player, Sommet pres, Random random) {
        ChampDeDistancesBloc champBloc = new ChampDeDistancesBloc(graphe, BossGeant.TAILLE_CASES);
        champBloc.calculer(champ.getSource());
        List<Sommet> candidats = new ArrayList<>();
        for (Sommet sommet : graphe.getSommetsTraversables()) {
            int distance = champBloc.distance(sommet.getCoordonnees().ligne(), sommet.getCoordonnees().colonne());
            if (distance >= DISTANCE_MIN_BOSS && distance != ChampDeDistancesBloc.INACCESSIBLE) {
                candidats.add(sommet);
            }
        }
        if (candidats.isEmpty()) {
            return null;
        }
        // Placé avant les monstres : toutes les cases sont encore libres
        Sommet ancre = pres == null
                ? candidats.get(random.nextInt(candidats.size()))
                : Collections.min(candidats, Comparator.comparingInt(sommet -> ecartCarre(sommet, pres)));
        return new BossGeant(type, niveauEnnemis(player), ancre, graphe, champ, champBloc, occupation, player);
    }

    /**
     * Carré de la distance à vol d'oiseau entre deux cases, en cases
     * @param a la première case
     * @param b la seconde case
     * @return l'écart au carré
     */
    private static int ecartCarre(Sommet a, Sommet b) {
        int dl = a.getCoordonnees().ligne() - b.getCoordonnees().ligne();
        int dc = a.getCoordonnees().colonne() - b.getCoordonnees().colonne();
        return dl * dl + dc * dc;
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
