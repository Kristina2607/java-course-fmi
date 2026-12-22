package bg.sofia.uni.fmi.mjt.vibe.batch;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;
import bg.sofia.uni.fmi.mjt.vibe.scoring.CheapestScoringStrategy;

public class BatchAssignerTest {
    private static final int LATENCY_MILLIS = 1000;
    private static final int CONTEXT_TOKENS = 100;
    private static final int ESTIMATED_TOKENS = 50;
    private static final double QUALITY_SCORE = 0.8;
    private static final double DELTA = 0.000001;

    private static final Set<Capability> CAPABILITIES = Set.of(Capability.CODING);

    private final ScoringStrategy strategy = new CheapestScoringStrategy();

    private Model createModel(String id, Set<Capability> capabilities,
        String cost, int capacity) {
        return new Model(id, capabilities, new BigDecimal(cost),
            LATENCY_MILLIS, CONTEXT_TOKENS, QUALITY_SCORE, capacity);
    }

    private Prompt createPrompt(String id, Set<Capability> capabilities) {
        return new Prompt(id, capabilities, ESTIMATED_TOKENS,
            new BigDecimal("5"), LATENCY_MILLIS);
    }

    @Test
    void testAssignWithEmptyPrompts() {
        Model model = createModel("ModelA", CAPABILITIES, "1", 2);

        BatchAssignment result = BatchAssigner.assign(List.of(model), List.of(), strategy);

        assertTrue(result.promptToModel().isEmpty());
        assertTrue(result.unassignedPromptIds().isEmpty());
        assertEquals(0.0, result.totalScore(), DELTA);
    }

    @Test
    void testAssignWithNoModels() {
        Prompt prompt = createPrompt("Prompt1", CAPABILITIES);

        BatchAssignment result = BatchAssigner.assign(
            List.of(), List.of(prompt), strategy);

        assertTrue(result.promptToModel().isEmpty());
        assertEquals(List.of(prompt.id()), result.unassignedPromptIds());
        assertEquals(0.0, result.totalScore(), DELTA);
    }

    @Test
    void testAssignRightCapacityAndPromptIdOrder() {
        Model model = createModel("ModelA", CAPABILITIES, "1", 1);

        Prompt first = createPrompt("Prompt1", CAPABILITIES);
        Prompt second = createPrompt("Prompt2", CAPABILITIES);
        Prompt third = createPrompt("Prompt3", CAPABILITIES);

        BatchAssignment result = BatchAssigner.assign(
            List.of(model), List.of(third, second, first), strategy);

        assertEquals(Map.of(first.id(), model.id()),
            result.promptToModel());

        assertEquals(List.of(third.id(), second.id()),
            result.unassignedPromptIds());

        assertEquals(0.5, result.totalScore(), DELTA);
    }

    @Test
    void testAssignWithEqualsScoresChoosesModelById() {
        Model modelA = createModel("ModelA", CAPABILITIES, "1", 1);
        Model modelB = createModel("ModelB", CAPABILITIES, "1", 1);

        Prompt prompt = createPrompt("Prompt1", CAPABILITIES);

        BatchAssignment result = BatchAssigner.assign(
            List.of(modelB, modelA), List.of(prompt), strategy);

        assertEquals(Map.of(prompt.id(), modelA.id()),
            result.promptToModel());

        assertTrue(result.unassignedPromptIds().isEmpty());
        assertEquals(0.5, result.totalScore(), DELTA);
    }

    @Test
    void testAssignFollowsGreedyAlgorithm() {
        Model modelA = createModel("ModelA", CAPABILITIES, "2", 1);
        Model modelB = createModel("ModelB", Set.of(Capability.CODING, Capability.VISION), "1", 1);

        Prompt first = createPrompt("Prompt1", CAPABILITIES);
        Prompt second = createPrompt("Prompt2", Set.of(Capability.VISION));

        BatchAssignment result = BatchAssigner.assign(
            List.of(modelA, modelB),
            List.of(second, first), strategy);

        assertEquals(Map.of(first.id(), modelB.id()), result.promptToModel());
        assertEquals(List.of(second.id()), result.unassignedPromptIds());
        assertEquals(0.5, result.totalScore(), DELTA);
    }
}
