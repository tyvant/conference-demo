package eurov2.generator;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GridFeaturesTest {

    @Test
    void popularLookingGrid() {
        GridFeatures f = GridFeatures.of(Grid.parse("1-2-3-7-13", "7-8"));
        assertThat(f.numbersUpTo31()).isEqualTo(5);
        assertThat(f.hasSeven()).isTrue();
        assertThat(f.hasThirteen()).isTrue();
        assertThat(f.consecutivePairs()).isEqualTo(2);
        assertThat(f.sum()).isEqualTo(26);
        assertThat(f.multiplesOfFive()).isZero();
        assertThat(f.starsFrom10()).isZero();
        assertThat(f.starSeven()).isTrue();
        assertThat(f.consecutiveStars()).isTrue();
    }

    @Test
    void unpopularLookingGrid() {
        GridFeatures f = GridFeatures.of(Grid.parse("32-35-40-44-50", "10-12"));
        assertThat(f.numbersUpTo31()).isZero();
        assertThat(f.hasSeven()).isFalse();
        assertThat(f.hasThirteen()).isFalse();
        assertThat(f.consecutivePairs()).isZero();
        assertThat(f.sum()).isEqualTo(201);
        assertThat(f.multiplesOfFive()).isEqualTo(3);
        assertThat(f.starsFrom10()).isEqualTo(2);
        assertThat(f.starSeven()).isFalse();
        assertThat(f.consecutiveStars()).isFalse();
    }

    @Test
    void boundaryOf31() {
        assertThat(GridFeatures.of(Grid.parse("31-32-33-34-36", "1-3")).numbersUpTo31()).isEqualTo(1);
    }
}
