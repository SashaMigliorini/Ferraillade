package inventaire;

import weapon.Rarete;

import java.util.Random;

/**
 * Bouclier rangeable dans l'inventaire : sa capacité (points de bouclier) dépend de son modèle et de sa rareté.
 * Chaque rareté augmente la capacité ; seul le mythique déclenche en plus une explosion autour du joueur.
 */
public class Bouclier implements Equipement {
    /**
     * Modèles de bouclier : nom, capacité de base et sprite
     */
    public enum Modele {
        // Vieille plaque de tôle rouillée : solide mais peu inspirée
        RUSTY_BERNARD("Rusty Bernard", 15, "/res/bouclier/rusty_bernard.png"),
        // Rondache en bois cerclée de laiton, toujours de mauvaise humeur
        GRUMPY_ODETTE("Grumpy Odette", 12, "/res/bouclier/grumpy_odette.png"),
        // Générateur d'énergie qui préfère ne pas trop se fatiguer
        LAZY_MARCEL("Lazy Marcel", 20, "/res/bouclier/lazy_marcel.png");

        private final String nom;
        private final int capaciteBase;
        private final String cheminImage;

        Modele(String nom, int capaciteBase, String cheminImage) {
            this.nom = nom;
            this.capaciteBase = capaciteBase;
            this.cheminImage = cheminImage;
        }
    }

    private final Modele modele;
    private final Rarete rarete;

    /**
     * @param modele le modèle du bouclier
     * @param rarete sa rareté, qui multiplie sa capacité
     */
    public Bouclier(Modele modele, Rarete rarete) {
        this.modele = modele;
        this.rarete = rarete;
    }

    /**
     * Crée un bouclier d'un modèle et d'une rareté tirés au hasard
     * @param random la source de hasard
     * @return le nouveau bouclier
     */
    public static Bouclier aleatoire(Random random) {
        return aleatoire(Rarete.tirer(random), random);
    }

    /**
     * Crée un bouclier d'un modèle tiré au hasard, avec la rareté demandée
     * @param rarete la rareté du bouclier
     * @param random la source de hasard
     * @return le nouveau bouclier
     */
    public static Bouclier aleatoire(Rarete rarete, Random random) {
        Modele[] modeles = Modele.values();
        return new Bouclier(modeles[random.nextInt(modeles.length)], rarete);
    }

    @Override
    public String getNom() {
        return modele.nom;
    }

    @Override
    public Rarete getRarete() {
        return rarete;
    }

    @Override
    public String getCheminImage() {
        return modele.cheminImage;
    }

    /**
     * Getter de la capacité du bouclier, rareté comprise
     * @return le nombre de points de bouclier
     */
    public int getCapacite() {
        // Propre aux boucliers : l'épique, sans effet ici, doit quand même être plus résistant que le rare
        double multiplicateur = switch (rarete) {
            case COMMUN -> 1.0;
            case RARE -> 1.5;
            case EPIQUE -> 2.0;
            case MYTHIQUE -> 3.0;
        };
        return (int) Math.ceil(modele.capaciteBase * multiplicateur);
    }

    /**
     * Indique si le bouclier déclenche une explosion autour du joueur
     * @return true pour un bouclier mythique
     */
    public boolean aUneExplosion() {
        return rarete == Rarete.MYTHIQUE;
    }
}
