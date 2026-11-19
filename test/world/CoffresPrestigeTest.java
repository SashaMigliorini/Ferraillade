package world;

import graphe.Graphe;
import graphe.Sommet;
import objet.ArmeAuSol;
import objet.BouclierAuSol;
import objet.ObjetAuSol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import tile.TileManager;
import weapon.Rarete;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests des coffres rouges de la salle finale : espèce imposée et butin de prestige
 */
class CoffresPrestigeTest {
    private static final Set<Rarete> PRESTIGE = Set.of(Rarete.EPIQUE, Rarete.MYTHIQUE);

    private Graphe graphe;
    private CollisionChecker collisionChecker;

    @BeforeEach
    void charger() {
        TileManager tileManager = new TileManager("/res/map/arene.txt");
        graphe = new Graphe(tileManager);
        collisionChecker = new CollisionChecker(tileManager);
    }

    @Test
    void troisCoffresTousRouges() {
        List<Coffre> coffres = GenerateurCoffres.generer(3, TypeCoffre.ROUGE, graphe, collisionChecker,
                graphe.GetSommet(10, 10), List.of(), new Random(1));
        assertEquals(3, coffres.size());
        for (Coffre coffre : coffres) {
            // Seul le coffre rouge occupe deux cases
            assertEquals(TypeCoffre.ROUGE.getLargeurCases(), coffre.getCases().size());
            for (Sommet case_ : coffre.getCases()) {
                assertTrue(!graphe.estTraversable(case_), "la case du coffre doit être bloquée");
            }
        }
    }

    @RepeatedTest(50)
    void butinDePrestige() {
        Coffre coffre = GenerateurCoffres.generer(1, TypeCoffre.ROUGE, graphe, collisionChecker,
                graphe.GetSommet(10, 10), List.of(), new Random()).getFirst();
        List<ObjetAuSol> butin = GenerateurButin.viderPrestige(coffre, graphe, List.of(), 7, new Random());

        assertEquals(4, butin.size(), "1 bouclier et 3 armes");
        BouclierAuSol bouclier = assertInstanceOf(BouclierAuSol.class, butin.getFirst());
        assertTrue(PRESTIGE.contains(bouclier.getBouclier().getRarete()));

        Set<Class<?>> modeles = new HashSet<>();
        for (ObjetAuSol objet : butin.subList(1, butin.size())) {
            ArmeAuSol arme = assertInstanceOf(ArmeAuSol.class, objet);
            assertTrue(PRESTIGE.contains(arme.getArme().getRarete()));
            assertTrue(arme.getArme().getEffet() != null, "une arme épique ou mythique a un effet");
            assertEquals(7, arme.getArme().getNiveau());
            assertTrue(modeles.add(arme.getArme().getClass()), "deux fois la même arme dans un coffre");
        }
    }

    @Test
    void leButinEstPoseSurDesCasesLibresDifferentes() {
        Coffre coffre = GenerateurCoffres.generer(1, TypeCoffre.ROUGE, graphe, collisionChecker,
                graphe.GetSommet(10, 10), List.of(), new Random(3)).getFirst();
        List<ObjetAuSol> butin = GenerateurButin.viderPrestige(coffre, graphe, List.of(), 1, new Random(3));
        Set<Sommet> cases = new HashSet<>();
        for (ObjetAuSol objet : butin) {
            assertTrue(graphe.estTraversable(objet.getCase()));
            assertTrue(cases.add(objet.getCase()), "deux objets sur la même case");
        }
    }
}
