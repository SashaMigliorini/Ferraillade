package world;

import graphe.Graphe;
import graphe.Sommet;
import soin.Biere;
import soin.ObjetSoin;
import soin.Pansement;
import soin.Seringue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pose les objets de soin sur la carte au lancement et tire l'espèce de chaque soin (aussi pour les coffres)
 */
public final class GenerateurObjetsSoin {
    // Chances de tirage sur 100 : pansement 50 %, bière 30 %, seringue 20 %
    private static final int CHANCE_PANSEMENT = 50;
    private static final int CHANCE_BIERE = 30;

    private GenerateurObjetsSoin() {}

    /**
     * Crée jusqu'à `nombre` objets de soin tirés au hasard, sur des cases traversables distinctes
     * et jamais sur la case du joueur
     * @param nombre le nombre d'objets voulus
     * @param graphe le graphe de la carte (les cases des coffres doivent déjà être bloquées)
     * @param caseJoueur la case de départ du joueur (null accepté)
     * @param random la source de hasard
     * @return les objets créés
     */
    public static List<ObjetSoin> generer(int nombre, Graphe graphe, Sommet caseJoueur, Random random) {
        List<Sommet> candidats = new ArrayList<>(graphe.getSommetsTraversables());
        Collections.shuffle(candidats, random);
        List<ObjetSoin> objets = new ArrayList<>(nombre);
        for (Sommet sommet : candidats) {
            if (objets.size() == nombre) {
                break;
            }
            if (sommet != caseJoueur && graphe.estTraversable(sommet)) {
                objets.add(creerAuHasard(sommet, random));
            }
        }
        return objets;
    }

    /**
     * Tire une espèce d'objet de soin selon les chances définies
     * @param case_ la case où poser l'objet
     * @param random la source de hasard
     * @return le nouvel objet
     */
    public static ObjetSoin creerAuHasard(Sommet case_, Random random) {
        int tirage = random.nextInt(100);
        if (tirage < CHANCE_PANSEMENT) {
            return new Pansement(case_);
        }
        if (tirage < CHANCE_PANSEMENT + CHANCE_BIERE) {
            return new Biere(case_);
        }
        return new Seringue(case_);
    }
}
