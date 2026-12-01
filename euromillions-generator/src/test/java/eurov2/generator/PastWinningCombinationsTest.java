package eurov2.generator;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class PastWinningCombinationsTest {

    @Test
    void loadsBundledFdjHistory() throws Exception {
        PastWinningCombinations past;
        try (var in = getClass().getResourceAsStream("/past-winning-combinations.csv")) {
            past = PastWinningCombinations.load(in);
        }
        assertThat(past.size()).isGreaterThanOrEqualTo(2002);
        assertThat(past.contains(Grid.parse("16-29-32-36-41", "7-9"))).isTrue();   // 13/02/2004, premier tirage
        assertThat(past.contains(Grid.parse("12-17-26-34-38", "5-9"))).isTrue();   // 27/11/2026
        assertThat(past.contains(Grid.parse("12-17-26-34-38", "5-10"))).isFalse();
    }

    @Test
    void ignoresCommentsAndOrder() {
        String csv = "# commentaire\n2020-01-01;5-4-3-2-1;2-1\n\n";
        PastWinningCombinations past = PastWinningCombinations.load(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));
        assertThat(past.size()).isEqualTo(1);
        assertThat(past.contains(Grid.parse("1-2-3-4-5", "1-2"))).isTrue();
    }
}
