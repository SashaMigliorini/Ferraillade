package world;

import graphe.Coordonnees;
import graphe.Graphe;
import graphe.Sommet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Place les coffres au hasard sur la carte, sans jamais couper un passage
 */
public final class GenerateurCoffres {
    // Nombre de cases (en ligne droite) laissées libres autour du joueur au départ
    private static final int DISTANCE_MIN_JOUEUR = 3;

    private GenerateurCoffres() {}

    /**
     * Crée jusqu'à `nombre` coffres d'espèces tirées au hasard. Un coffre n'est posé que sur des cases
     * entourées d'un anneau de cases traversables et sans autre coffre : le bloquer ne peut donc isoler
     * aucune zone de la carte. Chaque case occupée est retirée du graphe et devient un obstacle.
     * Une case d'origine trop étroite pour l'espèce tirée est simplement ignorée.
     * @param nombre le nombre de coffres voulus
     * @param graphe le graphe de la carte (modifié : les cases des coffres sont bloquées)
     * @param collisionChecker le vérificateur de collisions (les coffres y deviennent solides)
     * @param caseJoueur la case de départ du joueur, autour de laquelle rien n'est posé
     * @param casesReservees cases à laisser libres, ni occupées ni touchées par un coffre (ex. devant les portes)
     * @param random la source de hasard
     * @return les coffres créés
     */
    public static List<Coffre> generer(int nombre, Graphe graphe, CollisionChecker collisionChecker,
                                       Sommet caseJoueur, Collection<Sommet> casesReservees, Random random) {
        return generer(nombre, null, graphe, collisionChecker, caseJoueur, casesReservees, random);
    }

    /**
     * Comme generer, mais tous les coffres sont de l'espèce demandée
     * @param nombre le nombre de coffres voulus
     * @param espece l'espèce de tous les coffres, ou null pour la tirer au hasard pour chacun
     * @param graphe le graphe de la carte (modifié : les cases des coffres sont bloquées)
     * @param collisionChecker le vérificateur de collisions (les coffres y deviennent solides)
     * @param caseJoueur la case de départ du joueur, autour de laquelle rien n'est posé
     * @param casesReservees cases à laisser libres, ni occupées ni touchées par un coffre (ex. devant les portes)
     * @param random la source de hasard
     * @return les coffres créés
     */
    public static List<Coffre> generer(int nombre, TypeCoffre espece, Graphe graphe, CollisionChecker collisionChecker,
                                       Sommet caseJoueur, Collection<Sommet> casesReservees, Random random) {
        List<Sommet> candidats = new ArrayList<>(graphe.getSommetsTraversables());
        Collections.shuffle(candidats, random);
        TypeCoffre[] especes = TypeCoffre.values();

        List<Coffre> coffres = new ArrayList<>(nombre);
        for (Sommet sommet : candidats) {
            if (coffres.size() == nombre) {
                break;
            }
            TypeCoffre type = espece != null ? espece : especes[random.nextInt(especes.length)];
            if (!estEmplacementValide(sommet, type.getLargeurCases(), graphe, caseJoueur, casesReservees)) {
                continue;
            }
            Coordonnees origine = sommet.getCoordonnees();
            List<Sommet> cases = new ArrayList<>(type.getLargeurCases());
            for (int i = 0; i < type.getLargeurCases(); i++) {
                Sommet case_ = graphe.GetSommet(origine.ligne(), origine.colonne() + i);
                graphe.bloquer(case_);
                collisionChecker.ajouterObstacle(origine.ligne(), origine.colonne() + i);
                cases.add(case_);
            }
            coffres.add(new Coffre(type, cases));
        }
        return coffres;
    }

    /**
     * Un emplacement convient s'il est loin du joueur et si le rectangle formé par ses cases
     * et l'anneau qui les entoure est entièrement traversable et hors des cases réservées
     * (une case déjà prise par un coffre n'est plus traversable : deux coffres ne se touchent jamais)
     * @param sommet la case d'origine (la plus à gauche)
     * @param largeur le nombre de cases occupées vers la droite
     * @param graphe le graphe de la carte
     * @param caseJoueur la case de départ du joueur (null accepté)
     * @param casesReservees cases interdites, dans le coffre comme dans son anneau
     * @return true si un coffre peut y être posé
     */
    private static boolean estEmplacementValide(Sommet sommet, int largeur, Graphe graphe, Sommet caseJoueur,
                                                Collection<Sommet> casesReservees) {
        Coordonnees c = sommet.getCoordonnees();
        if (caseJoueur != null) {
            Coordonnees j = caseJoueur.getCoordonnees();
            for (int i = 0; i < largeur; i++) {
                int ecart = Math.max(Math.abs(c.ligne() - j.ligne()), Math.abs(c.colonne() + i - j.colonne()));
                if (ecart < DISTANCE_MIN_JOUEUR) {
                    return false;
                }
            }
        }
        for (int dl = -1; dl <= 1; dl++) {
            for (int dc = -1; dc <= largeur; dc++) {
                Sommet voisin = graphe.GetSommet(c.ligne() + dl, c.colonne() + dc);
                if (voisin == null || !graphe.estTraversable(voisin) || casesReservees.contains(voisin)) {
                    return false;
                }
            }
        }
        return true;
    }
}
