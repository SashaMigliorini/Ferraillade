package graphe;

/**
 * Position d'une case de la carte, repérée par sa ligne et sa colonne.
 * Record : equals et hashCode sont générés, ce qui permet de l'utiliser comme clé de Map
 * @param ligne l'indice de la ligne
 * @param colonne l'indice de la colonne
 */
public record Coordonnees(int ligne, int colonne) {
}
