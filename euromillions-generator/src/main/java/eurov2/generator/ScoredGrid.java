package eurov2.generator;

/**
 * Grille générée et son score.
 *
 * @param coWinnersMultiplier co-gagnants attendus par rapport à une grille moyenne (0.6 = 40 % de moins)
 * @param popularityRank      part des grilles uniformes au moins aussi peu populaires (0.05 = top 5 % des moins jouées)
 */
public record ScoredGrid(int[] numbers, int[] stars, double score, double coWinnersMultiplier, double popularityRank) {}
