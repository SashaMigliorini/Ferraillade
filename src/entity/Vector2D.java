package entity;

/**
 * Classe représentant un vecteur 2D
 */
public class Vector2D {
    private double x;
    private double y;

    /**
     * Getter de la coordonner X
     * @return x
     */
    public double getX() {
        return x;
    }

    /**
     * Getter de la coordonner y
     * @return y
     */
    public double getY() {
        return y;
    }

    public Vector2D() {
        this.x = 0.0;
        this.y = 0.0;
    }

    public Vector2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Méthode pour obtenir une copie du vecteur
     * @return une nouvelle instance de Vector2D identique à celui-ci
     */
    public Vector2D getVector2D(){
        return new Vector2D(this.x, this.y);
    }

    /**
     * Méthode pour mettre à jour les coordonnées du vecteur
     * @param x nouvelle valeur de la coordonnée x
     * @param y nouvelle valeur de la coordonnée y
     */
    public void setVector2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Méthode pour ajouter deux vecteurs
     * @param other le vecteur à ajouter
     */
    public void add(Vector2D other) {
        this.x += other.x;
        this.y += other.y;
    }

    /**
     * Méthode pour multiplier le vecteur par un scalaire
     * @param scalar le scalaire à multiplier
     */
    public void multiply(double scalar) {
        this.x *= scalar;
        this.y *= scalar;
    }

    /**
     * Méthode pour calculer la norme (longueur) du vecteur
     * @return la norme du vecteur
     */
    public double length() {
        return Math.sqrt(x * x + y * y);
    }

    /**
     * Méthode pour normaliser le vecteur pour lui donner une norme (longueur) égale à 1 tout en conservant sa direction et son sens d'origine.
     */
    public void normalize() {
        double len = length();
        if (len != 0) {
            this.x /= len;
            this.y /= len;
        }
    }
}