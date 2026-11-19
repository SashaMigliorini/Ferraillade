package inventaire;

import org.junit.jupiter.api.Test;
import weapon.Rarete;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du ramassage d'un bouclier dans l'inventaire et des boucliers de rareté imposée
 */
class BouclierAuSolTest {

    @Test
    void unBouclierRamasseEstPorteSiLaCaseEstVide() {
        Inventaire inventaire = new Inventaire();
        Bouclier bouclier = new Bouclier(Bouclier.Modele.LAZY_MARCEL, Rarete.EPIQUE);
        assertNull(inventaire.getBouclier());
        assertTrue(inventaire.ajouterBouclier(bouclier));
        assertSame(bouclier, inventaire.getBouclier());
    }

    @Test
    void leBouclierPorteEstPrevenu() {
        Inventaire inventaire = new Inventaire();
        Bouclier[] recu = new Bouclier[1];
        inventaire.setEcouteurBouclier(b -> recu[0] = b);
        Bouclier bouclier = new Bouclier(Bouclier.Modele.GRUMPY_ODETTE, Rarete.MYTHIQUE);
        inventaire.ajouterBouclier(bouclier);
        assertSame(bouclier, recu[0]);
    }

    @Test
    void unSecondBouclierVaDansLeSac() {
        Inventaire inventaire = new Inventaire();
        Bouclier porte = new Bouclier(Bouclier.Modele.RUSTY_BERNARD, Rarete.COMMUN);
        Bouclier nouveau = new Bouclier(Bouclier.Modele.LAZY_MARCEL, Rarete.MYTHIQUE);
        inventaire.ajouterBouclier(porte);
        assertTrue(inventaire.ajouterBouclier(nouveau));
        assertSame(porte, inventaire.getBouclier(), "le bouclier porté ne change pas");
        assertSame(nouveau, inventaire.get(new Inventaire.Emplacement(Inventaire.Zone.SAC, 0)));
    }

    @Test
    void sacPleinLeBouclierResteAuSol() {
        Inventaire inventaire = new Inventaire();
        inventaire.ajouterBouclier(new Bouclier(Bouclier.Modele.RUSTY_BERNARD, Rarete.COMMUN));
        for (int i = 0; i < Inventaire.NB_SAC; i++) {
            assertTrue(inventaire.ajouterBouclier(new Bouclier(Bouclier.Modele.GRUMPY_ODETTE, Rarete.COMMUN)));
        }
        assertFalse(inventaire.veutBouclier());
        assertFalse(inventaire.ajouterBouclier(new Bouclier(Bouclier.Modele.LAZY_MARCEL, Rarete.MYTHIQUE)));
    }

    @Test
    void laRareteDemandeeEstRespectee() {
        Random random = new Random(42);
        for (int i = 0; i < 100; i++) {
            assertEquals(Rarete.EPIQUE, Bouclier.aleatoire(Rarete.EPIQUE, random).getRarete());
            assertEquals(Rarete.MYTHIQUE, Bouclier.aleatoire(Rarete.MYTHIQUE, random).getRarete());
        }
    }
}
