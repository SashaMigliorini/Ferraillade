package world;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du chemin reliant les cartes : la salle du boss final n'est accessible qu'au bout du chemin
 */
class CheminCartesTest {

    @Test
    void laCarteDeDepartNAPasDePortePrecedente() {
        assertEquals(-1, World.cartePrecedente(0));
        assertFalse(World.estSalleFinale(0));
    }

    @Test
    void laSalleFinaleEstLaDerniereCarteEtUnCulDeSac() {
        int derniere = World.nbCartes() - 1;
        assertTrue(World.estSalleFinale(derniere));
        assertEquals(-1, World.carteSuivante(derniere));
        assertEquals(derniere - 1, World.cartePrecedente(derniere));
    }

    @Test
    void leCheminTraverseToutesLesCartesAvantLaSalleFinale() {
        Set<Integer> visitees = new HashSet<>();
        int carte = 0;
        while (!World.estSalleFinale(carte)) {
            assertTrue(visitees.add(carte), "boucle sur la carte " + carte);
            int suivante = World.carteSuivante(carte);
            assertEquals(carte + 1, suivante);
            // Chaque porte suivante a sa porte retour
            assertEquals(carte, World.cartePrecedente(suivante));
            carte = suivante;
        }
        assertEquals(World.nbCartes() - 1, visitees.size(), "toutes les autres cartes précèdent la salle finale");
    }

    @Test
    void aucuneAutrePorteNeMeneALaSalleFinale() {
        int salle = World.nbCartes() - 1;
        for (int i = 0; i < World.nbCartes(); i++) {
            if (i != salle - 1) {
                assertFalse(World.carteSuivante(i) == salle || World.cartePrecedente(i) == salle,
                        "la carte " + i + " mène à la salle finale");
            }
        }
    }
}
