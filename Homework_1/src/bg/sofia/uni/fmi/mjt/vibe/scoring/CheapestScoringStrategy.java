package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class CheapestScoringStrategy extends ValidateScoringStrategy {

    @Override

    public double score(Model model, Prompt prompt) {
        validateModelAndPrompt(model, prompt);
        return 1 / (1 + model.costPerKToken().doubleValue());
    }
}
