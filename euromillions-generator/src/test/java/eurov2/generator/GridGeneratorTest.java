package eurov2.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class GridGeneratorTest {

    private final PopularityScorer scorer = new PopularityScorer(new PopularityWeights());
    private final ScoreDistribution dist = new ScoreDistribution(scorer, 50_000, 1);

    private GridGenerator generator(GeneratorProperties props, Set<Grid> past, long seed) {
        return new GridGenerator(scorer, dist, new PastWinningCombinations(past), new SplittableRandom(seed), props);
    }

    @Test
    void everyGeneratedGridIsBelowThreshold() {
        GridGenerator gen = generator(new GeneratorProperties(), Set.of(), 1);
        List<ScoredGrid> grids = gen.generate(500);
        assertThat(grids).hasSize(500).allSatisfy(g -> {
            assertThat(g.score()).isLessThanOrEqualTo(gen.threshold());
            assertThat(g.popularityRank()).isLessThanOrEqualTo(0.11);
            assertThat(g.coWinnersMultiplier()).isLessThan(1.0);
        });
        assertThat(grids.stream().map(g -> Grid.of(g.numbers(), g.stars())).distinct()).hasSize(500);
    }

    @Test
    void explicitScoreThresholdOverridesQuantile() {
        GeneratorProperties props = new GeneratorProperties();
        props.setMaxScore(-0.2);
        assertThat(generator(props, Set.of(), 1).threshold()).isEqualTo(-0.2);
    }

    @Test
    void rejectsPastWinners() {
        GeneratorProperties props = new GeneratorProperties();
        props.setMaxQuantile(1.0);
        Grid past = Grid.parse("32-35-40-44-50", "10-12");
        assertThat(generator(props, Set.of(past), 1).isAcceptable(past)).isFalse();
        props.setExcludePastWinners(false);
        assertThat(generator(props, Set.of(past), 1).isAcceptable(past)).isTrue();
    }

    @Test
    void rejectsTooPopularGrid() {
        assertThat(generator(new GeneratorProperties(), Set.of(), 1).isAcceptable(Grid.parse("1-2-3-7-13", "7-8"))).isFalse();
    }

    @Test
    void failsCleanlyWhenThresholdIsImpossible() {
        GeneratorProperties props = new GeneratorProperties();
        props.setMaxScore(-100.0);
        props.setMaxAttempts(1000);
        assertThatThrownBy(() -> generator(props, Set.of(), 1).generate(1)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void withoutThresholdSamplingIsUniform() {
        GeneratorProperties props = new GeneratorProperties();
        props.setMaxQuantile(1.0);
        props.setExcludePastWinners(false);
        int n = 20_000;
        int[] numberCounts = new int[51];
        int[] starCounts = new int[13];
        for (ScoredGrid g : generator(props, Set.of(), 3).generate(n)) {
            for (int x : g.numbers()) numberCounts[x]++;
            for (int x : g.stars()) starCounts[x]++;
        }
        assertThat(chiSquare(numberCounts, 1, 50, n * 5 / 50.0)).isLessThan(85.4);  // khi2(49) p=0.001
        assertThat(chiSquare(starCounts, 1, 12, n * 2 / 12.0)).isLessThan(31.3);    // khi2(11) p=0.001
    }

    @Test
    void acceptedGridsLeanAwayFromPopularFeatures() {
        double meanUpTo31 = generator(new GeneratorProperties(), Set.of(), 5).generate(2000).stream()
                .mapToInt(g -> GridFeatures.of(Grid.of(g.numbers(), g.stars())).numbersUpTo31()).average().orElseThrow();
        assertThat(meanUpTo31).isLessThan(5 * 31 / 50.0);
    }

    private static double chiSquare(int[] counts, int from, int to, double expected) {
        double chi = 0;
        for (int i = from; i <= to; i++) chi += Math.pow(counts[i] - expected, 2) / expected;
        return chi;
    }
}
