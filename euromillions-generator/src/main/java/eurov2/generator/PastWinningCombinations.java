package eurov2.generator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/** Combinaisons gagnantes passées (historiques FDJ depuis le 13/02/2004), à exclure. */
public class PastWinningCombinations {

    private final Set<Grid> grids;

    public PastWinningCombinations(Set<Grid> grids) {
        this.grids = Set.copyOf(grids);
    }

    /** Format : une ligne "date;n1-n2-n3-n4-n5;e1-e2", lignes "#" ignorées. */
    public static PastWinningCombinations load(InputStream in) {
        Set<Grid> grids = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.strip();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(";");
                grids.add(Grid.parse(parts[1], parts[2]));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new PastWinningCombinations(grids);
    }

    public boolean contains(Grid grid) {
        return grids.contains(grid);
    }

    public int size() {
        return grids.size();
    }
}
