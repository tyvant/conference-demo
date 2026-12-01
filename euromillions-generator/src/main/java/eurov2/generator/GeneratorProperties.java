package eurov2.generator;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Paramètres du générateur. Le seuil se règle soit par quantile (maxQuantile = 0.10 : on ne garde
 * que les 10 % de grilles les moins populaires), soit directement par score (maxScore, prioritaire).
 */
@Validated
@ConfigurationProperties(prefix = "generator")
public class GeneratorProperties {

    @DecimalMin("0.0001") @DecimalMax("1.0")
    private double maxQuantile = 0.10;
    /** Seuil de score explicite ; s'il est renseigné, il remplace maxQuantile. */
    private Double maxScore;
    @Min(1)
    private int maxAttempts = 1_000_000;
    @Min(1000)
    private int calibrationSamples = 200_000;
    private long calibrationSeed = 20161;
    private boolean excludePastWinners = true;

    public double getMaxQuantile() { return maxQuantile; }
    public void setMaxQuantile(double v) { maxQuantile = v; }
    public Double getMaxScore() { return maxScore; }
    public void setMaxScore(Double v) { maxScore = v; }
    public int getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(int v) { maxAttempts = v; }
    public int getCalibrationSamples() { return calibrationSamples; }
    public void setCalibrationSamples(int v) { calibrationSamples = v; }
    public long getCalibrationSeed() { return calibrationSeed; }
    public void setCalibrationSeed(long v) { calibrationSeed = v; }
    public boolean isExcludePastWinners() { return excludePastWinners; }
    public void setExcludePastWinners(boolean v) { excludePastWinners = v; }
}
