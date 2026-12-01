package eurov2.generator;

/**
 * Caractéristiques d'une grille retenues par l'étude de phase 1 (significatives sur 2016-2022
 * et répliquées sur 2023-2026).
 */
public record GridFeatures(
        int numbersUpTo31,
        boolean hasSeven,
        boolean hasThirteen,
        int consecutivePairs,
        int sum,
        int multiplesOfFive,
        int starsFrom10,
        boolean starSeven,
        boolean consecutiveStars) {

    public static GridFeatures of(Grid grid) {
        int[] n = grid.numbers();
        int[] s = grid.stars();
        int upTo31 = 0, sum = 0, mult5 = 0, consecutive = 0;
        boolean seven = false, thirteen = false;
        for (int i = 0; i < n.length; i++) {
            if (n[i] <= 31) upTo31++;
            if (n[i] % 5 == 0) mult5++;
            if (n[i] == 7) seven = true;
            if (n[i] == 13) thirteen = true;
            if (i > 0 && n[i] - n[i - 1] == 1) consecutive++;
            sum += n[i];
        }
        int starsFrom10 = 0;
        boolean starSeven = false;
        for (int star : s) {
            if (star >= 10) starsFrom10++;
            if (star == 7) starSeven = true;
        }
        return new GridFeatures(upTo31, seven, thirteen, consecutive, sum, mult5,
                starsFrom10, starSeven, s[1] - s[0] == 1);
    }
}
