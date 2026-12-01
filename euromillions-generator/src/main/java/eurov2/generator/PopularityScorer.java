package eurov2.generator;

import org.springframework.stereotype.Component;

/** Score de popularité : combinaison linéaire des caractéristiques, en échelle log. Plus bas = moins joué. */
@Component
public class PopularityScorer {

    private final PopularityWeights w;

    public PopularityScorer(PopularityWeights weights) {
        this.w = weights;
    }

    public double score(Grid grid) {
        GridFeatures f = GridFeatures.of(grid);
        return w.getNumberUpTo31() * f.numbersUpTo31()
                + (f.hasSeven() ? w.getSeven() : 0)
                + (f.hasThirteen() ? w.getThirteen() : 0)
                + w.getConsecutivePair() * f.consecutivePairs()
                + w.getSumPer10() * f.sum() / 10.0
                + w.getMultipleOfFive() * f.multiplesOfFive()
                + w.getStarFrom10() * f.starsFrom10()
                + (f.starSeven() ? w.getStarSeven() : 0)
                + (f.consecutiveStars() ? w.getConsecutiveStars() : 0);
    }
}
