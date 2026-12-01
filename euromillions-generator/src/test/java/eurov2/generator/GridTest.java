package eurov2.generator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class GridTest {

    @Test
    void sortsNumbersAndStars() {
        Grid g = Grid.of(new int[]{41, 6, 13, 39, 9}, new int[]{12, 2});
        assertThat(g.numbers()).containsExactly(6, 9, 13, 39, 41);
        assertThat(g.stars()).containsExactly(2, 12);
        assertThat(g.key()).isEqualTo("6-9-13-39-41|2-12");
    }

    @Test
    void equalityIgnoresInputOrder() {
        assertThat(Grid.parse("5-4-3-2-1", "2-1")).isEqualTo(Grid.parse("1-2-3-4-5", "1-2"))
                .hasSameHashCodeAs(Grid.parse("1-2-3-4-5", "1-2"));
    }

    @Test
    void rejectsInvalidGrids() {
        assertThatThrownBy(() -> Grid.of(new int[]{1, 2, 3, 4}, new int[]{1, 2})).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Grid.of(new int[]{1, 2, 3, 4, 51}, new int[]{1, 2})).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Grid.of(new int[]{0, 2, 3, 4, 5}, new int[]{1, 2})).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Grid.of(new int[]{1, 1, 3, 4, 5}, new int[]{1, 2})).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Grid.of(new int[]{1, 2, 3, 4, 5}, new int[]{13, 2})).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Grid.of(new int[]{1, 2, 3, 4, 5}, new int[]{3, 3})).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void isImmutable() {
        int[] numbers = {1, 2, 3, 4, 5};
        Grid g = Grid.of(numbers, new int[]{1, 2});
        numbers[0] = 50;
        g.numbers()[1] = 49;
        assertThat(g.numbers()).containsExactly(1, 2, 3, 4, 5);
    }
}
