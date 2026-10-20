package algoparcour;

import graphe.Coordonnees;
import graphe.Sommet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Algorithme A* : plus court chemin entre deux sommets du graphe de la carte
 */
public class AStar {

    /**
     * Calcule le plus court chemin entre deux sommets
     * @param depart le sommet de départ
     * @param arrivee le sommet à atteindre
     * @return la liste des sommets du chemin, départ exclu et arrivée incluse, vide si l'arrivée est inaccessible
     */
    public static List<Sommet> chercherChemin(Sommet depart, Sommet arrivee) {
        // coût réel depuis le départ
        Map<Sommet, Integer> coutDepuisDepart = new HashMap<>();
        // sommet précédent sur le meilleur chemin connu, pour reconstruire le chemin
        Map<Sommet, Sommet> precedent = new HashMap<>();
        Set<Sommet> visites = new HashSet<>();
        PriorityQueue<Sommet> aVisiter = new PriorityQueue<>(
                Comparator.comparingInt(s -> coutDepuisDepart.get(s) + heuristique(s, arrivee))
        );

        coutDepuisDepart.put(depart, 0);
        aVisiter.add(depart);

        while (!aVisiter.isEmpty()) {
            Sommet courant = aVisiter.poll();
            if (courant == arrivee) {
                return reconstruireChemin(precedent, arrivee);
            }
            // un sommet peut être dans la file plusieurs fois : on ne traite que la première sortie
            if (!visites.add(courant)) {
                continue;
            }

            for (Sommet voisin : courant.getVoisins()) {
                int nouveauCout = coutDepuisDepart.get(courant) + 1;
                if (nouveauCout < coutDepuisDepart.getOrDefault(voisin, Integer.MAX_VALUE)) {
                    coutDepuisDepart.put(voisin, nouveauCout);
                    precedent.put(voisin, courant);
                    aVisiter.add(voisin);
                }
            }
        }
        return new ArrayList<>();
    }

    /**
     * Estime le coût restant entre deux sommets avec la distance de Manhattan
     * (exacte sans obstacle, car on ne se déplace qu'en haut, bas, gauche et droite)
     * @param a le premier sommet
     * @param b le second sommet
     * @return le nombre de cases entre a et b
     */
    private static int heuristique(Sommet a, Sommet b) {
        Coordonnees ca = a.getCoordonnees();
        Coordonnees cb = b.getCoordonnees();
        return Math.abs(ca.ligne() - cb.ligne()) + Math.abs(ca.colonne() - cb.colonne());
    }

    /**
     * Remonte les précédents depuis l'arrivée pour obtenir le chemin dans l'ordre
     * @param precedent le sommet précédent de chaque sommet atteint
     * @param arrivee le sommet d'arrivée
     * @return la liste des sommets du départ (exclu) à l'arrivée (incluse)
     */
    private static List<Sommet> reconstruireChemin(Map<Sommet, Sommet> precedent, Sommet arrivee) {
        List<Sommet> chemin = new ArrayList<>();
        for (Sommet s = arrivee; precedent.containsKey(s); s = precedent.get(s)) {
            chemin.add(s);
        }
        Collections.reverse(chemin);
        return chemin;
    }
}
