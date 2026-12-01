package eurov2.generator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.random.RandomGenerator;

/**
 * Tire une grille uniformément puis la rejette si son score dépasse le seuil ou si c'est une
 * ancienne combinaison gagnante. Les grilles acceptées sont donc uniformes parmi les grilles
 * admissibles.
 *
 * <p>Rappel : cela ne change pas la probabilité de gagner (1 sur 139 838 160 pour le jackpot),
 * seulement le partage du gain en cas de victoire. L'espérance de gain reste négative.
 */
public class GridGenerator {

    private final PopularityScorer scorer;
    private final ScoreDistribution distribution;
    private final PastWinningCombinations pastWinners;
    private final RandomGenerator random;
    private final double threshold;
    private final int maxAttempts;
    private final boolean excludePastWinners;

    public GridGenerator(PopularityScorer scorer, ScoreDistribution distribution, PastWinningCombinations pastWinners,
                         RandomGenerator random, GeneratorProperties props) {
        this.scorer = scorer;
        this.distribution = distribution;
        this.pastWinners = pastWinners;
        this.random = random;
        this.threshold = props.getMaxScore() != null ? props.getMaxScore() : distribution.quantile(props.getMaxQuantile());
        this.maxAttempts = props.getMaxAttempts();
        this.excludePastWinners = props.isExcludePastWinners();
    }

    public double threshold() {
        return threshold;
    }

    public boolean isAcceptable(Grid grid) {
        return scorer.score(grid) <= threshold && !(excludePastWinners && pastWinners.contains(grid));
    }

    /** Génère {@code count} grilles distinctes. */
    public List<ScoredGrid> generate(int count) {
        List<ScoredGrid> result = new ArrayList<>(count);
        Set<Grid> seen = new HashSet<>();
        int attempts = 0;
        while (result.size() < count) {
            if (++attempts > maxAttempts) {
                throw new IllegalStateException("Aucune grille acceptée après " + maxAttempts
                        + " tirages : seuil trop strict (" + threshold + ")");
            }
            Grid grid = UniformGridSampler.sample(random);
            if (isAcceptable(grid) && seen.add(grid)) {
                double score = scorer.score(grid);
                result.add(new ScoredGrid(grid.numbers(), grid.stars(), score,
                        distribution.coWinnersMultiplier(score), distribution.rank(score)));
            }
        }
        return result;
    }
}
