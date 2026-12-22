package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class FastestScoringStrategy extends ValidateScoringStrategy {
    private static final double LATENCY_NORMALIZATION = 1000.0;

    @Override
    public double score(Model model, Prompt prompt) {
        validateModelAndPrompt(model, prompt);
        return 1 / (1 + model.latencyMillis() / LATENCY_NORMALIZATION);
    }
}
