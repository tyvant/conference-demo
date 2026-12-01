package eurov2.generator;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.security.SecureRandom;
import java.util.random.RandomGenerator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
@EnableConfigurationProperties({PopularityWeights.class, GeneratorProperties.class})
public class GeneratorConfiguration {

    @Bean
    ScoreDistribution scoreDistribution(PopularityScorer scorer, GeneratorProperties props) {
        return new ScoreDistribution(scorer, props.getCalibrationSamples(), props.getCalibrationSeed());
    }

    @Bean
    PastWinningCombinations pastWinningCombinations() {
        try (InputStream in = new ClassPathResource("past-winning-combinations.csv").getInputStream()) {
            return PastWinningCombinations.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Bean
    GridGenerator gridGenerator(PopularityScorer scorer, ScoreDistribution distribution,
                                PastWinningCombinations pastWinners, GeneratorProperties props) {
        RandomGenerator random = new SecureRandom();
        return new GridGenerator(scorer, distribution, pastWinners, random, props);
    }
}
