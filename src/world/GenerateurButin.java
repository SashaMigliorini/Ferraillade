package world;

import graphe.Coordonnees;
import graphe.Graphe;
import graphe.Sommet;
import inventaire.Bouclier;
import objet.ArmeAuSol;
import objet.BouclierAuSol;
import objet.ObjetAuSol;
import weapon.ClumsyRoger;
import weapon.DrunkenRaymond;
import weapon.Effet;
import weapon.FilthyNorbert;
import weapon.GreasyGustave;
import weapon.Rarete;
import weapon.SweatyGerard;
import weapon.Weapon;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Tire le contenu d'un coffre qu'on vient d'ouvrir et le pose au sol autour de lui.
 * Un coffre contient de 1 à NB_MAX_OBJETS objets : des armes, jamais deux fois la même dans un coffre,
 * des boucliers et des objets de soin, identiques ou non.
 */
public final class GenerateurButin {
    private static final int NB_MAX_OBJETS = 8;
    // Chances sur 100 qu'un objet du coffre soit une arme (tant qu'il reste des armes à tirer), sinon un soin
    private static final int CHANCE_ARME = 35;
    // Chances sur 100 qu'un objet du coffre (qui n'est pas une arme) soit un bouclier, sinon un soin
    private static final int CHANCE_BOUCLIER = 20;
    // Armes trouvables dans les coffres : toutes sauf le Reckless Hubert, que le joueur a dès le départ
    private static final List<Supplier<Weapon>> ARMES = List.of(
            GreasyGustave::new, FilthyNorbert::new, SweatyGerard::new, DrunkenRaymond::new, ClumsyRoger::new
    );
    // Coffre de prestige (salle du boss final) : nombre d'armes, toutes différentes, en plus d'un bouclier
    private static final int NB_ARMES_PRESTIGE = 3;
    // Coffre de prestige : chances sur 100 qu'un objet soit mythique plutôt qu'épique
    private static final int CHANCE_MYTHIQUE_PRESTIGE = 35;
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private GenerateurButin() {}

    /**
     * Tire le contenu du coffre et pose chaque objet sur une case libre, la plus proche possible du coffre
     * @param coffre le coffre qui vient d'être ouvert
     * @param graphe le graphe de la carte
     * @param objetsExistants les objets déjà posés, pour ne pas en empiler deux sur la même case
     * @param niveau le niveau du joueur : les armes sorties du coffre sont de ce niveau
     * @param random la source de hasard
     * @return les objets posés (moins que tirés seulement si la carte manque de cases libres)
     */
    public static List<ObjetAuSol> vider(Coffre coffre, Graphe graphe, Collection<ObjetAuSol> objetsExistants,
                                         int niveau, Random random) {
        int nombre = 1 + random.nextInt(NB_MAX_OBJETS);
        List<Sommet> cases = casesLibresAutour(coffre, graphe, objetsExistants, nombre);
        List<Supplier<Weapon>> armesRestantes = new ArrayList<>(ARMES);
        List<ObjetAuSol> butin = new ArrayList<>(cases.size());
        for (Sommet case_ : cases) {
            if (!armesRestantes.isEmpty() && random.nextInt(100) < CHANCE_ARME) {
                // Retirée de la liste : la même arme ne peut pas sortir deux fois de ce coffre
                Weapon arme = armesRestantes.remove(random.nextInt(armesRestantes.size())).get();
                // Chaque arme sort avec une rareté tirée au hasard, et un effet si elle est épique ou mythique
                arme.avecRarete(Rarete.tirer(random), Effet.tirer(random)).avecNiveau(niveau);
                butin.add(new ArmeAuSol(arme, case_));
            } else if (random.nextInt(100) < CHANCE_BOUCLIER) {
                butin.add(new BouclierAuSol(Bouclier.aleatoire(random), case_));
            } else {
                butin.add(GenerateurObjetsSoin.creerAuHasard(case_, random));
            }
        }
        return butin;
    }

    /**
     * Tire le contenu d'un coffre de prestige : NB_ARMES_PRESTIGE armes différentes et un bouclier,
     * tous épiques ou mythiques (jamais de soin), posés sur les cases libres les plus proches du coffre
     * @param coffre le coffre qui vient d'être ouvert
     * @param graphe le graphe de la carte
     * @param objetsExistants les objets déjà posés, pour ne pas en empiler deux sur la même case
     * @param niveau le niveau du joueur : les armes sorties du coffre sont de ce niveau
     * @param random la source de hasard
     * @return les objets posés (moins que prévu seulement si la carte manque de cases libres)
     */
    public static List<ObjetAuSol> viderPrestige(Coffre coffre, Graphe graphe, Collection<ObjetAuSol> objetsExistants,
                                                 int niveau, Random random) {
        List<Sommet> cases = casesLibresAutour(coffre, graphe, objetsExistants, NB_ARMES_PRESTIGE + 1);
        List<Supplier<Weapon>> armesRestantes = new ArrayList<>(ARMES);
        List<ObjetAuSol> butin = new ArrayList<>(cases.size());
        for (int i = 0; i < cases.size(); i++) {
            if (i == 0) {
                butin.add(new BouclierAuSol(Bouclier.aleatoire(rareteDePrestige(random), random), cases.get(i)));
            } else {
                Weapon arme = armesRestantes.remove(random.nextInt(armesRestantes.size())).get();
                arme.avecRarete(rareteDePrestige(random), Effet.tirer(random)).avecNiveau(niveau);
                butin.add(new ArmeAuSol(arme, cases.get(i)));
            }
        }
        return butin;
    }

    /**
     * Rareté d'un objet de coffre de prestige : épique, ou mythique avec CHANCE_MYTHIQUE_PRESTIGE chances sur 100
     * @param random la source de hasard
     * @return Rarete.EPIQUE ou Rarete.MYTHIQUE
     */
    private static Rarete rareteDePrestige(Random random) {
        return random.nextInt(100) < CHANCE_MYTHIQUE_PRESTIGE ? Rarete.MYTHIQUE : Rarete.EPIQUE;
    }

    /**
     * Parcours en largeur depuis les cases du coffre : renvoie les `nombre` cases traversables
     * et sans objet les plus proches, dans l'ordre de distance
     * @param coffre le coffre
     * @param graphe le graphe de la carte
     * @param objetsExistants les objets déjà posés
     * @param nombre le nombre de cases voulues
     * @return au plus `nombre` cases libres
     */
    private static List<Sommet> casesLibresAutour(Coffre coffre, Graphe graphe, Collection<ObjetAuSol> objetsExistants, int nombre) {
        Set<Sommet> occupees = new HashSet<>();
        for (ObjetAuSol objet : objetsExistants) {
            occupees.add(objet.getCase());
        }
        Set<Sommet> vus = new HashSet<>(coffre.getCases());
        Queue<Sommet> file = new ArrayDeque<>(coffre.getCases());
        List<Sommet> libres = new ArrayList<>(nombre);
        while (!file.isEmpty() && libres.size() < nombre) {
            Coordonnees c = file.poll().getCoordonnees();
            for (int[] d : DIRECTIONS) {
                Sommet voisin = graphe.GetSommet(c.ligne() + d[0], c.colonne() + d[1]);
                if (voisin == null || !graphe.estTraversable(voisin) || !vus.add(voisin)) {
                    continue;
                }
                file.add(voisin);
                if (!occupees.contains(voisin) && libres.size() < nombre) {
                    libres.add(voisin);
                }
            }
        }
        return libres;
    }
}
