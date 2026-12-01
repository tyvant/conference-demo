package eurov2.generator;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Poids du score de popularité, en échelle log : un poids w multiplie le nombre attendu de
 * co-gagnants par exp(w). Valeurs par défaut : régression de phase 1 sur le rang 4+2
 * (le plus proche d'une grille complète), données FDJ 2016-2026.
 */
@ConfigurationProperties(prefix = "popularity.weights")
public class PopularityWeights {

    private double numberUpTo31 = 0.113;
    private double seven = 0.094;
    private double thirteen = 0.057;
    private double consecutivePair = -0.090;
    /** Par tranche de 10 points de somme des numéros. */
    private double sumPer10 = -0.024;
    private double multipleOfFive = -0.031;
    private double starFrom10 = -0.255;
    private double starSeven = 0.125;
    private double consecutiveStars = -0.146;

    public double getNumberUpTo31() { return numberUpTo31; }
    public void setNumberUpTo31(double v) { numberUpTo31 = v; }
    public double getSeven() { return seven; }
    public void setSeven(double v) { seven = v; }
    public double getThirteen() { return thirteen; }
    public void setThirteen(double v) { thirteen = v; }
    public double getConsecutivePair() { return consecutivePair; }
    public void setConsecutivePair(double v) { consecutivePair = v; }
    public double getSumPer10() { return sumPer10; }
    public void setSumPer10(double v) { sumPer10 = v; }
    public double getMultipleOfFive() { return multipleOfFive; }
    public void setMultipleOfFive(double v) { multipleOfFive = v; }
    public double getStarFrom10() { return starFrom10; }
    public void setStarFrom10(double v) { starFrom10 = v; }
    public double getStarSeven() { return starSeven; }
    public void setStarSeven(double v) { starSeven = v; }
    public double getConsecutiveStars() { return consecutiveStars; }
    public void setConsecutiveStars(double v) { consecutiveStars = v; }
}
