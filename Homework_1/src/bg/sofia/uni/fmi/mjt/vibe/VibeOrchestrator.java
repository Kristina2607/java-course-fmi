package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.analysis.CapabilityGapAnalyzer;
import bg.sofia.uni.fmi.mjt.vibe.analysis.FleetStatisticsCalculator;
import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.batch.BatchAssigner;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VibeOrchestrator implements VibeOrchestratorAPI {
    private final Map<String, Model> models;
    private record ScoredModel(Model model, double score) { }

    public VibeOrchestrator() {
        models = new HashMap<>();
    }

    @Override
    public Model registerModel(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (models.containsKey(model.id())) {
            throw new ModelAlreadyExistsException("This model already exists in the collection");
        }

        models.put(model.id(), model);
        return model;
    }

    @Override
    public Model deregisterModel(String modelId) {
        if (modelId == null || modelId.isBlank()) {
            throw new IllegalArgumentException("Model cannot be null or blank");
        }

        Model removedModel = models.remove(modelId);
        if (removedModel == null) {
            throw new ModelNotFoundException("Model does not exist");
        }

        return removedModel;
    }

    private static void rankModels(List<ScoredModel> models) {
        models.sort(new Comparator<ScoredModel>() {
            @Override 
            public int compare(ScoredModel first, ScoredModel second) {
                int scoreComparison = Double.compare(second.score(), first.score());
                
                if (scoreComparison != 0) {
                    return scoreComparison;
                }
                return first.model().id().compareTo(second.model().id());
            }    
        });
    }

    @Override
    public List<Model> findEligibleModels(Prompt prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        List<Model> result = new ArrayList<>();
        for (Model model : models.values()) {
            if (model.isEligible(prompt)) {
                result.add(model);
            }
        }
        result.sort(new Comparator<Model>() {
            @Override 
            public int compare(Model first, Model second) {
                return first.id().compareTo(second.id());
            }
        });

        return List.copyOf(result);
    }

    @Override
    public RoutingResult route(Prompt prompt, ScoringStrategy strategy) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        List<Model> eligiibleModels = findEligibleModels(prompt);
        if (eligiibleModels.isEmpty()) {
            throw new NoEligibleModelException("No model satisfies the prompt's hard constraints");
        }

        List<ScoredModel> scoredModels = new ArrayList<>();
        for (Model model : eligiibleModels) {
            double score = strategy.score(model, prompt);
            scoredModels.add(new ScoredModel(model, score));
        }

        rankModels(scoredModels);
        ScoredModel chosenModel = scoredModels.get(0);

        List<Model> alternatives = new ArrayList<>();
        for (int i = 1; i < scoredModels.size(); i++) {
            alternatives.add(scoredModels.get(i).model());
        }

        return new RoutingResult(prompt, chosenModel.model(), chosenModel.score(), alternatives);
    }

    private static void validatePrompts(List<Prompt> prompts) {
        if (prompts == null) {
            throw new IllegalArgumentException("Prompts cannot be null");
        }

        for (Prompt prompt : prompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Neither prompt can be null");
            }
        }
    }

    @Override
    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
        validatePrompts(prompts);
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        return BatchAssigner.assign(models.values(), prompts, strategy);
    }

    /**
     * Same contract as routeBatch, but returns an assignment whose total score is the
     * MAXIMUM achievable under the capacity constraints (ties broken deterministically
     * as specified in the "Bonus" section below).
     *
     * <p>This method is OPTIONAL (bonus). If you choose not to implement it, throw an
     * UnsupportedOperationException from its body so the project still compiles.
     *
     * @throws IllegalArgumentException if prompts is null, contains null, or strategy is null
     */
    @Override
    public BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy) {
        throw new UnsupportedOperationException();
    }

    @Override 
    public List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit) {
        validatePrompts(prompts);
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit should be positive");
        }

        return CapabilityGapAnalyzer.analyze(models.values(), prompts, limit);
    }

    @Override
    public FleetStatistics getFleetStatistics(List<Prompt> observedPrompts) {
        validatePrompts(observedPrompts);
        return FleetStatisticsCalculator.calculate(models.values(), observedPrompts);
    }
}
