package bg.sofia.uni.fmi.mjt.vibe.batch;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

public final class BatchAssigner {
    private BatchAssigner() {
    }

    private record ScoredPair(Prompt prompt, Model model, double score) {
    }

    public static BatchAssignment assign(Collection<Model> models, 
        List<Prompt> prompts, ScoringStrategy strategy) {
        List<ScoredPair> pairs = generateEligiblePairs(models, prompts, strategy);
        rankPairs(pairs);

        Map<String, Integer> capacities = initializeCapacities(models);
        Map<String, String> assignments = new HashMap<>();
        double totalScore = 0.0;

        for (ScoredPair pair : pairs) {
            String promptId = pair.prompt().id();
            String modelId = pair.model().id();
            int remainingCapacity = capacities.get(modelId);

            if (!assignments.containsKey(promptId) && remainingCapacity > 0) {
                assignments.put(promptId, modelId);
                capacities.put(modelId, remainingCapacity - 1);
                totalScore += pair.score();
            }
        }

        List<String> unassignedPrompts = findUnassignedPrompts(prompts, assignments);
        return new BatchAssignment(assignments, unassignedPrompts, totalScore);
    }

    private static List<ScoredPair> generateEligiblePairs(Collection<Model> models, 
        List<Prompt> prompts, ScoringStrategy strategy) {
        List<ScoredPair> pairs = new ArrayList<>();
        
        for (Prompt prompt : prompts) {
            for (Model model : models) {
                if (model.isEligible(prompt)) {
                    double score = strategy.score(model, prompt);
                    pairs.add(new ScoredPair(prompt, model, score));
                }
            }
        }
        return pairs;
    }

    private static void rankPairs(List<ScoredPair> pairs) {
        pairs.sort(new Comparator<ScoredPair>() {
            @Override 
            public int compare(ScoredPair first, ScoredPair second) {
                int comparisonScore = Double.compare(second.score(), first.score());
                if (comparisonScore != 0) {
                    return comparisonScore;
                }
                
                int comparisonPromptId = first.prompt().id().compareTo(second.prompt().id());
                if (comparisonPromptId != 0) {
                    return comparisonPromptId;
                }
                return first.model().id().compareTo(second.model().id());
            }
        });
    }

    private static Map<String, Integer> initializeCapacities(Collection<Model> models) {
        Map<String, Integer> remainingCapacities = new HashMap<>();   
        
        for (Model model : models) {
            remainingCapacities.put(model.id(), model.capacity());
        }
        return remainingCapacities;
    }

    private static List<String> findUnassignedPrompts(List<Prompt> prompts, Map<String, String> assignments) {
        List<String> unassignedPromptIds = new ArrayList<>();

        for (Prompt prompt : prompts) {
            if (!assignments.containsKey(prompt.id())) {
                unassignedPromptIds.add(prompt.id());
            }
        }
        return unassignedPromptIds;
    }

}
