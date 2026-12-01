package eurov2.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class ScoreDistributionTest {

    private final PopularityScorer scorer = new PopularityScorer(new PopularityWeights());
    private final ScoreDistribution dist = new ScoreDistribution(scorer, 100_000, 1);

    @Test
    void quantileMatchesIndependentSample() {
        double t = dist.quantile(0.10);
        SplittableRandom random = new SplittableRandom(99);
        int n = 50_000, below = 0;
        for (int i = 0; i < n; i++) if (scorer.score(UniformGridSampler.sample(random)) <= t) below++;
        assertThat((double) below / n).isCloseTo(0.10, within(0.01));
    }

    @Test
    void rankIsInverseOfQuantile() {
        assertThat(dist.rank(dist.quantile(0.25))).isCloseTo(0.25, within(0.01));
        assertThat(dist.quantile(1.0)).isInfinite();
    }

    @Test
    void multiplierIsCentredOnAverageGrid() {
        SplittableRandom random = new SplittableRandom(7);
        double sum = 0;
        int n = 50_000;
        for (int i = 0; i < n; i++) sum += dist.coWinnersMultiplier(scorer.score(UniformGridSampler.sample(random)));
        assertThat(sum / n).isCloseTo(1.0, within(0.01));
        // Ordre de grandeur de la phase 1 : les 10 % les moins populaires ~0,6x.
        assertThat(dist.coWinnersMultiplier(dist.quantile(0.10))).isBetween(0.6, 0.8);
    }
}
