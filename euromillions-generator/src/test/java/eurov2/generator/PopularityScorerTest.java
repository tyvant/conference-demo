package eurov2.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class PopularityScorerTest {

    private final PopularityWeights w = new PopularityWeights();
    private final PopularityScorer scorer = new PopularityScorer(w);

    @Test
    void scoreIsWeightedSumOfFeatures() {
        // 1-2-3-7-13 / 7-8 : 5 numéros <= 31, 7, 13, 2 paires consécutives, somme 26, étoile 7, étoiles consécutives
        double expected = 5 * 0.113 + 0.094 + 0.057 + 2 * -0.090 + 2.6 * -0.024 + 0.125 - 0.146;
        assertThat(scorer.score(Grid.parse("1-2-3-7-13", "7-8"))).isCloseTo(expected, within(1e-12));
    }

    @Test
    void replacingHighNumberByBirthdayNumberIncreasesScore() {
        double high = scorer.score(Grid.parse("4-20-33-41-46", "2-9"));
        double low = scorer.score(Grid.parse("4-20-29-41-46", "2-9"));
        assertThat(low - high).isCloseTo(0.113 + 0.4 * 0.024, within(1e-12));
    }

    @Test
    void highStarsLowerScore() {
        assertThat(scorer.score(Grid.parse("4-20-33-41-46", "10-12")))
                .isLessThan(scorer.score(Grid.parse("4-20-33-41-46", "3-5")));
    }

    @Test
    void weightsAreConfigurable() {
        w.setStarFrom10(0);
        assertThat(scorer.score(Grid.parse("4-20-33-41-46", "10-12")))
                .isCloseTo(scorer.score(Grid.parse("4-20-33-41-46", "3-5")), within(1e-12));
    }
}
