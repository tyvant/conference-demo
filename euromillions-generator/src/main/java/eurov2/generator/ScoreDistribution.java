package eurov2.generator;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * Distribution du score sur des grilles uniformes, estimée par Monte-Carlo (graine fixe, donc
 * reproductible). Sert à convertir un quantile en seuil et à exprimer un score en multiplicateur
 * de co-gagnants par rapport à une grille moyenne.
 */
public class ScoreDistribution {

    private final double[] sortedScores;
    private final double logMeanExp;

    public ScoreDistribution(PopularityScorer scorer, int samples, long seed) {
        SplittableRandom random = new SplittableRandom(seed);
        double[] scores = new double[samples];
        double sumExp = 0;
        for (int i = 0; i < samples; i++) {
            scores[i] = scorer.score(UniformGridSampler.sample(random));
            sumExp += Math.exp(scores[i]);
        }
        Arrays.sort(scores);
        this.sortedScores = scores;
        this.logMeanExp = Math.log(sumExp / samples);
    }

    /** Score tel qu'une fraction q des grilles uniformes a un score inférieur ou égal. */
    public double quantile(double q) {
        if (q >= 1) return Double.POSITIVE_INFINITY;
        int idx = (int) Math.floor(q * (sortedScores.length - 1));
        return sortedScores[Math.max(0, idx)];
    }

    /** Fraction des grilles uniformes ayant un score inférieur ou égal. */
    public double rank(double score) {
        int idx = Arrays.binarySearch(sortedScores, Math.nextUp(score));
        int insertion = idx >= 0 ? idx : -idx - 1;
        return (double) insertion / sortedScores.length;
    }

    /** Nombre attendu de co-gagnants relatif à la moyenne des grilles (1.0 = grille moyenne). */
    public double coWinnersMultiplier(double score) {
        return Math.exp(score - logMeanExp);
    }
}
