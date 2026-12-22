package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class BalancedScoringStrategy extends ValidateScoringStrategy {
    private static final double COST_SCORE_COEFFICIENT = 0.3;
    private static final double SPEED_SCORE_COEFFICIENT = 0.2;
    private static final double QUALITY_SCORE_COEFFICIENT = 0.3;
    private static final double HEADROOOM_SCORE_COEFFICIENT = 0.2;
    private static final double NORMALIZATION = 1000.0;

    @Override
    public double score(Model model, Prompt prompt) {
        validateModelAndPrompt(model, prompt);
        double costScore = 1 / (1 + model.costPerKToken().doubleValue());
        double speedScore = 1 / (1 + model.latencyMillis() / NORMALIZATION);
        double qualityScore = model.qualityScore();
        double headroomScore = Math.min(1, model.contextWindowTokens() / (2.0 * prompt.estimatedTokens()));

        double vibeScore = COST_SCORE_COEFFICIENT * costScore
            + SPEED_SCORE_COEFFICIENT * speedScore
            + QUALITY_SCORE_COEFFICIENT * qualityScore 
            + HEADROOOM_SCORE_COEFFICIENT * headroomScore;

        return vibeScore;
    }
}
