package eurov2.generator;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Une grille Euromillions : 5 numéros distincts parmi 1-50, 2 étoiles distinctes parmi 1-12, triés. */
public record Grid(int[] numbers, int[] stars) {

    public static final int NUMBER_COUNT = 5;
    public static final int MAX_NUMBER = 50;
    public static final int STAR_COUNT = 2;
    public static final int MAX_STAR = 12;

    public Grid {
        numbers = validate(numbers, NUMBER_COUNT, MAX_NUMBER, "numéros");
        stars = validate(stars, STAR_COUNT, MAX_STAR, "étoiles");
    }

    public static Grid of(int[] numbers, int[] stars) {
        return new Grid(numbers, stars);
    }

    /** Parse "1-2-3-4-5" et "6-7". */
    public static Grid parse(String numbers, String stars) {
        return new Grid(parseInts(numbers), parseInts(stars));
    }

    private static int[] parseInts(String s) {
        return Arrays.stream(s.trim().split("-")).mapToInt(x -> Integer.parseInt(x.trim())).toArray();
    }

    private static int[] validate(int[] values, int count, int max, String label) {
        if (values == null || values.length != count) {
            throw new IllegalArgumentException("Il faut exactement " + count + " " + label);
        }
        int[] sorted = values.clone();
        Arrays.sort(sorted);
        for (int i = 0; i < sorted.length; i++) {
            if (sorted[i] < 1 || sorted[i] > max) {
                throw new IllegalArgumentException(label + " hors de 1-" + max + " : " + sorted[i]);
            }
            if (i > 0 && sorted[i] == sorted[i - 1]) {
                throw new IllegalArgumentException(label + " en double : " + sorted[i]);
            }
        }
        return sorted;
    }

    @Override
    public int[] numbers() {
        return numbers.clone();
    }

    @Override
    public int[] stars() {
        return stars.clone();
    }

    /** Clé canonique, par exemple "3-15-29-35-47|3-4". */
    public String key() {
        return join(numbers) + "|" + join(stars);
    }

    private static String join(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(Collectors.joining("-"));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Grid g && Arrays.equals(numbers, g.numbers) && Arrays.equals(stars, g.stars);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(numbers) + Arrays.hashCode(stars);
    }

    @Override
    public String toString() {
        return key();
    }
}
