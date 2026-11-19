package inventaire;

import weapon.ClumsyRoger;
import weapon.DrunkenRaymond;
import weapon.Effet;
import weapon.FilthyNorbert;
import weapon.GreasyGustave;
import weapon.Rarete;
import weapon.RecklessHubert;
import weapon.SweatyGerard;
import weapon.Weapon;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Inventaire du joueur : 3 armes portées, 1 bouclier porté et un sac de 10 places (armes ou boucliers)
 */
public class Inventaire {
    public static final int NB_ARMES = 3;
    public static final int NB_SAC = 10;

    /**
     * Zones de l'inventaire et ce qu'elles acceptent
     */
    public enum Zone {
        ARMES(NB_ARMES),
        BOUCLIER(1),
        SAC(NB_SAC);

        private final int taille;

        Zone(int taille) {
            this.taille = taille;
        }

        /**
         * Getter du nombre de cases de la zone
         * @return le nombre de cases
         */
        public int getTaille() {
            return taille;
        }

        /**
         * Indique si un objet peut être rangé dans une case de cette zone
         * @param objet l'objet (null = case vide, toujours accepté)
         * @return true si l'objet a sa place ici
         */
        public boolean accepte(Equipement objet) {
            return switch (this) {
                case ARMES -> objet == null || objet instanceof Weapon;
                case BOUCLIER -> objet == null || objet instanceof Bouclier;
                case SAC -> true;
            };
        }
    }

    /**
     * Une case de l'inventaire
     * @param zone la zone de la case
     * @param index sa position dans la zone, à partir de 0
     */
    public record Emplacement(Zone zone, int index) {}

    private static final List<Supplier<Weapon>> ARMES = List.of(
            RecklessHubert::new, GreasyGustave::new, FilthyNorbert::new,
            SweatyGerard::new, DrunkenRaymond::new, ClumsyRoger::new
    );

    private final Equipement[][] cases = new Equipement[Zone.values().length][];
    // Arme principale, toujours rangée dans une case d'arme portée ; null si aucune arme n'est portée
    private Weapon armeCourante;
    // Prévenu chaque fois que l'arme principale change (ex. le panneau d'arme du HUD)
    private Consumer<Weapon> ecouteurArme = arme -> { };
    // Prévenu chaque fois que le bouclier porté change (ex. le joueur, dont il fixe les points de bouclier)
    private Consumer<Bouclier> ecouteurBouclier = bouclier -> { };

    public Inventaire() {
        for (Zone zone : Zone.values()) {
            cases[zone.ordinal()] = new Equipement[zone.getTaille()];
        }
    }

    /**
     * Objet rangé dans une case
     * @param emplacement la case
     * @return l'objet, ou null si la case est vide
     */
    public Equipement get(Emplacement emplacement) {
        return cases[emplacement.zone().ordinal()][emplacement.index()];
    }

    /**
     * Déplace l'objet d'une case vers une autre. Si la case d'arrivée est occupée, les deux objets
     * sont échangés. Rien ne bouge si l'un des deux objets n'a pas sa place dans sa nouvelle case
     * (ex. un bouclier dans une case d'arme).
     * @param depart la case de l'objet déplacé
     * @param arrivee la case visée
     * @return true si le déplacement a eu lieu
     */
    public boolean deplacer(Emplacement depart, Emplacement arrivee) {
        if (!peutDeplacer(depart, arrivee)) {
            return false;
        }
        Bouclier bouclierAvant = getBouclier();
        Equipement deplace = get(depart);
        Equipement remplace = get(arrivee);
        cases[depart.zone().ordinal()][depart.index()] = remplace;
        cases[arrivee.zone().ordinal()][arrivee.index()] = deplace;
        // Une arme qui passe du sac à l'équipement devient l'arme principale (y compris lors d'un échange)
        if (arrivee.zone() == Zone.ARMES && depart.zone() != Zone.ARMES && deplace instanceof Weapon arme) {
            definirArmeCourante(arme);
        } else if (depart.zone() == Zone.ARMES && arrivee.zone() != Zone.ARMES && remplace instanceof Weapon arme) {
            definirArmeCourante(arme);
        }
        verifierArmeCourante();
        if (getBouclier() != bouclierAvant) {
            ecouteurBouclier.accept(getBouclier());
        }
        return true;
    }

    /**
     * Getter du bouclier porté
     * @return le bouclier de la case de bouclier, ou null si elle est vide
     */
    public Bouclier getBouclier() {
        return (Bouclier) cases[Zone.BOUCLIER.ordinal()][0];
    }

    /**
     * Met un bouclier dans la case de bouclier porté (en remplaçant l'éventuel précédent) et prévient l'écouteur
     * @param bouclier le bouclier à porter (null pour vider la case)
     */
    public void equiperBouclier(Bouclier bouclier) {
        if (bouclier == getBouclier()) {
            return;
        }
        cases[Zone.BOUCLIER.ordinal()][0] = bouclier;
        ecouteurBouclier.accept(bouclier);
    }

    /**
     * Indique s'il reste une place pour un bouclier ramassé : la case de bouclier ou une case du sac
     * @return true si ajouterBouclier le prendrait
     */
    public boolean veutBouclier() {
        return getBouclier() == null || premiereCaseLibre(Zone.SAC) != null;
    }

    /**
     * Range un bouclier ramassé : il est porté si la case de bouclier est vide, sinon il va dans le sac
     * @param bouclier le bouclier ramassé
     * @return true si le bouclier a été rangé
     */
    public boolean ajouterBouclier(Bouclier bouclier) {
        if (getBouclier() == null) {
            equiperBouclier(bouclier);
            return true;
        }
        Emplacement libre = premiereCaseLibre(Zone.SAC);
        if (libre == null) {
            return false;
        }
        cases[Zone.SAC.ordinal()][libre.index()] = bouclier;
        return true;
    }

    /**
     * Enregistre l'objet à prévenir chaque fois que le bouclier porté change
     * (déplacement dans la fenêtre d'inventaire, équipement)
     * @param ecouteur reçoit le nouveau bouclier porté (null si la case est vide)
     */
    public void setEcouteurBouclier(Consumer<Bouclier> ecouteur) {
        this.ecouteurBouclier = ecouteur;
    }

    /**
     * Getter de l'arme principale
     * @return l'arme en cours, ou null si aucune arme n'est portée
     */
    public Weapon getArmeCourante() {
        return armeCourante;
    }

    /**
     * Fait de l'arme rangée dans une case d'arme portée l'arme principale
     * @param emplacement la case choisie
     * @return true si la case est une case d'arme portée et contient une arme
     */
    public boolean choisirArme(Emplacement emplacement) {
        if (emplacement.zone() != Zone.ARMES || !(get(emplacement) instanceof Weapon arme)) {
            return false;
        }
        definirArmeCourante(arme);
        return true;
    }

    /**
     * Enregistre l'objet à prévenir chaque fois que l'arme principale change
     * (clic dans la fenêtre, déplacement, molette, ramassage)
     * @param ecouteur reçoit la nouvelle arme principale (null si aucune arme n'est portée)
     */
    public void setEcouteurArme(Consumer<Weapon> ecouteur) {
        this.ecouteurArme = ecouteur;
    }

    /**
     * Change l'arme principale et prévient l'écouteur si elle est différente
     * @param arme la nouvelle arme principale (null accepté)
     */
    private void definirArmeCourante(Weapon arme) {
        if (arme != armeCourante) {
            armeCourante = arme;
            ecouteurArme.accept(arme);
        }
    }

    /**
     * Armes rangées dans les cases d'armes portées, dans l'ordre des cases
     * @return une nouvelle liste, éventuellement vide
     */
    public List<Weapon> getArmesPortees() {
        List<Weapon> portees = new ArrayList<>(NB_ARMES);
        for (Equipement objet : cases[Zone.ARMES.ordinal()]) {
            if (objet instanceof Weapon arme) {
                portees.add(arme);
            }
        }
        return portees;
    }

    /**
     * Passe à une autre arme portée, en boucle, en sautant les cases vides
     * @param decalage le nombre de crans (positif : arme suivante, négatif : arme précédente)
     */
    public void changerArme(int decalage) {
        List<Weapon> portees = getArmesPortees();
        if (portees.isEmpty()) {
            return;
        }
        int index = Math.max(0, portees.indexOf(armeCourante));
        definirArmeCourante(portees.get(Math.floorMod(index + decalage, portees.size())));
    }

    /**
     * Indique si ramasser une arme apporte quelque chose : un modèle absent de l'inventaire (s'il reste
     * une case libre), ou une version plus rare d'un modèle déjà rangé
     * @param arme l'arme au sol
     * @return true si ajouterArme la prendrait
     */
    public boolean veutArme(Weapon arme) {
        Emplacement meme = emplacementDuModele(arme);
        if (meme != null) {
            return get(meme).getRarete().compareTo(arme.getRarete()) < 0;
        }
        return premiereCaseLibre(Zone.ARMES) != null || premiereCaseLibre(Zone.SAC) != null;
    }

    /**
     * Range une arme ramassée. Une version plus rare remplace l'ancienne dans sa case ; sinon l'arme va
     * dans la première case d'arme portée libre (et devient l'arme principale), à défaut dans le sac.
     * @param arme l'arme ramassée
     * @return true si l'arme a été rangée
     */
    public boolean ajouterArme(Weapon arme) {
        if (!veutArme(arme)) {
            return false;
        }
        Emplacement meme = emplacementDuModele(arme);
        if (meme != null) {
            Equipement ancienne = get(meme);
            cases[meme.zone().ordinal()][meme.index()] = arme;
            if (ancienne == armeCourante) {
                definirArmeCourante(arme);
            }
            return true;
        }
        Emplacement libre = premiereCaseLibre(Zone.ARMES);
        if (libre != null) {
            cases[Zone.ARMES.ordinal()][libre.index()] = arme;
            definirArmeCourante(arme);
        } else {
            libre = premiereCaseLibre(Zone.SAC);
            cases[Zone.SAC.ordinal()][libre.index()] = arme;
        }
        return true;
    }

    /**
     * Case (portée ou sac) qui contient une arme du même modèle
     * @param arme l'arme de référence
     * @return l'emplacement trouvé, ou null
     */
    private Emplacement emplacementDuModele(Weapon arme) {
        for (Zone zone : List.of(Zone.ARMES, Zone.SAC)) {
            Equipement[] zoneCases = cases[zone.ordinal()];
            for (int i = 0; i < zoneCases.length; i++) {
                if (zoneCases[i] != null && zoneCases[i].getClass() == arme.getClass()) {
                    return new Emplacement(zone, i);
                }
            }
        }
        return null;
    }

    /**
     * Première case vide d'une zone
     * @param zone la zone
     * @return l'emplacement, ou null si la zone est pleine
     */
    private Emplacement premiereCaseLibre(Zone zone) {
        Equipement[] zoneCases = cases[zone.ordinal()];
        for (int i = 0; i < zoneCases.length; i++) {
            if (zoneCases[i] == null) {
                return new Emplacement(zone, i);
            }
        }
        return null;
    }

    /**
     * Si l'arme principale n'est plus portée (rangée dans le sac), la remplace par la première arme portée
     */
    private void verifierArmeCourante() {
        List<Weapon> portees = getArmesPortees();
        if (!portees.contains(armeCourante)) {
            definirArmeCourante(portees.isEmpty() ? null : portees.getFirst());
        }
    }

    /**
     * Indique si deplacer(depart, arrivee) ferait bouger quelque chose : la case de départ contient un objet,
     * et chacun des deux objets a sa place dans sa nouvelle case
     * @param depart la case de l'objet déplacé
     * @param arrivee la case visée
     * @return true si le déplacement (ou l'échange) est possible
     */
    public boolean peutDeplacer(Emplacement depart, Emplacement arrivee) {
        Equipement deplace = get(depart);
        return deplace != null && !depart.equals(arrivee)
                && arrivee.zone().accepte(deplace) && depart.zone().accepte(get(arrivee));
    }

    /**
     * Remplit l'inventaire d'objets tirés au hasard, pour tester la fenêtre :
     * 3 armes portées, 1 bouclier porté, et un sac rempli aux deux tiers environ
     * @param random la source de hasard
     */
    public void remplirAleatoirement(Random random) {
        for (int i = 0; i < NB_ARMES; i++) {
            cases[Zone.ARMES.ordinal()][i] = armeAleatoire(random);
        }
        equiperBouclier(Bouclier.aleatoire(random));
        for (int i = 0; i < NB_SAC; i++) {
            int tirage = random.nextInt(3);
            cases[Zone.SAC.ordinal()][i] = switch (tirage) {
                case 0 -> armeAleatoire(random);
                case 1 -> Bouclier.aleatoire(random);
                default -> null;
            };
        }
        definirArmeCourante((Weapon) cases[Zone.ARMES.ordinal()][0]);
    }

    /**
     * Crée une arme tirée au hasard, avec une rareté (et un effet si elle est épique ou mythique)
     * @param random la source de hasard
     * @return la nouvelle arme
     */
    private static Weapon armeAleatoire(Random random) {
        return ARMES.get(random.nextInt(ARMES.size())).get().avecRarete(Rarete.tirer(random), Effet.tirer(random));
    }
}
