package bg.sofia.uni.fmi.mjt.vibe;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;

import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;

import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;
import bg.sofia.uni.fmi.mjt.vibe.scoring.CheapestScoringStrategy;
import bg.sofia.uni.fmi.mjt.vibe.scoring.FastestScoringStrategy;

public class VibeOrchestratorTest {
    private static final int LATENCY_MILLIS = 1000;
    private static final int CONTEXT_TOKENS = 100;
    private static final int ESTIMATED_TOKENS = 50;
    private static final double QUALITY_SCORE = 0.8;
    private static final int CAPACITY = 2;
    private static final double DELTA = 0.000001;

    private VibeOrchestrator orchestrator;
    private Model modelA;
    private Model modelB;
    private Model modelC;
    private Prompt prompt;
    private ScoringStrategy strategy;
    
    @BeforeEach
    void setUp() {
        orchestrator = new VibeOrchestrator();
        strategy = new CheapestScoringStrategy();
        modelA = new Model("ModelA", Set.of(Capability.CODING),
            new BigDecimal("1"), LATENCY_MILLIS,
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY);

        modelB = new Model("ModelB", Set.of(Capability.CODING),
            new BigDecimal("2"), LATENCY_MILLIS,
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY);

        modelC = new Model("ModelC", Set.of(Capability.VISION),
            new BigDecimal("3"), LATENCY_MILLIS,
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY);

        prompt = new Prompt("Prompt1", Set.of(Capability.CODING),
            ESTIMATED_TOKENS, new BigDecimal("5"), LATENCY_MILLIS);
    }

    @Test
    void testRegisterModelSuccessfully() {
        assertSame(modelA, orchestrator.registerModel(modelA));
        assertEquals(List.of(modelA), orchestrator.findEligibleModels(prompt));
    }

    @Test
    void testRegisterModelWithNullModel() {
        assertThrows(IllegalArgumentException.class, 
            () -> orchestrator.registerModel(null));
    }

    @Test
    void testRegisterModelWithDuplicateId() {
        orchestrator.registerModel(modelA);
        assertThrows(ModelAlreadyExistsException.class, 
            () -> orchestrator.registerModel(modelA));
    }

    @Test
    void testDeregisterModelSuccessfully() {
        orchestrator.registerModel(modelA);

        assertSame(modelA, orchestrator.deregisterModel(modelA.id()));
        assertTrue(orchestrator.findEligibleModels(prompt).isEmpty());
    }

    @Test
    void testDeregisterModelWithNullId() {
        assertThrows(IllegalArgumentException.class, 
            () -> orchestrator.deregisterModel(null));
    }

    @Test
    void testDeregisterModelWithBlankId() {
        assertThrows(IllegalArgumentException.class, 
            () -> orchestrator.deregisterModel(""));
    }

    @Test
    void testDeregisterModelWithNonExistingModel() {
        assertThrows(ModelNotFoundException.class, 
            () -> orchestrator.deregisterModel(modelA.id()));
    }

    @Test
    void testFindEligibleModelsReturnsSortedEligibleModels() {
        orchestrator.registerModel(modelB);
        orchestrator.registerModel(modelC);
        orchestrator.registerModel(modelA);

        assertEquals(List.of(modelA, modelB),
            orchestrator.findEligibleModels(prompt));
    }

    @Test
    void testFindEligibleModelsWithNoEligibleModels() {
        orchestrator.registerModel(modelC);
        assertTrue(orchestrator.findEligibleModels(prompt).isEmpty());
    }

    @Test
    void testFindEligibleModelsReturnsUnmodifiableList() {
        orchestrator.registerModel(modelA);
        List<Model> result = orchestrator.findEligibleModels(prompt);

        assertThrows(UnsupportedOperationException.class,
            () -> result.add(modelB));
    }

    @Test
    void testFindEligibleModelsWithNullPrompt() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.findEligibleModels(null));
    }

    @Test
    void testRouteChoosesModelWithHigestScore() {
        orchestrator.registerModel(modelB);
        orchestrator.registerModel(modelC);
        orchestrator.registerModel(modelA);

        RoutingResult result = orchestrator.route(prompt, strategy);

        assertEquals(prompt, result.prompt());
        assertEquals(modelA, result.chosenModel());
        assertEquals(0.5, result.score(), DELTA);
        assertEquals(List.of(modelB), result.alternatives());
    }

    @Test
    void testRouteWithEqualScoresChoosesModelById() {
        orchestrator.registerModel(modelB);
        orchestrator.registerModel(modelA);

        RoutingResult result = orchestrator.route(
            prompt, new FastestScoringStrategy());

        assertEquals(modelA, result.chosenModel());
        assertEquals(List.of(modelB), result.alternatives());
    }

    @Test
    void testRouteWithNullPrompt() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.route(null, strategy));
    }

    @Test
    void testRouteWithNullStrategy() {
        orchestrator.registerModel(modelC);

        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.route(prompt, null));
    }

    @Test
    void testRouteWithNoEligibbleModels() {
        assertThrows(NoEligibleModelException.class,
            () -> orchestrator.route(prompt, strategy));
    }

    @Test
    void testRouteBatchWithNullPrompts() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.routeBatch(null, strategy));
    }

    @Test
    void testRouteBatchWithNullPromptElement() {
        List<Prompt> prompts = Arrays.asList(prompt, null);

        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.routeBatch(prompts, strategy));
    }

    @Test
    void testRouteBatchWithNullStrategy() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.routeBatch(List.of(prompt), null));
    }

    @Test
    void testRouteBatchAssignsPromptsSuccessfully() {
        orchestrator.registerModel(modelA);
        orchestrator.registerModel(modelB);

        Prompt secondPrompt = new Prompt("Prompt2", prompt.requiredCapabilities(), 
            ESTIMATED_TOKENS, prompt.maxCostPerKToken(), LATENCY_MILLIS);

        Prompt thirdPrompt = new Prompt("Prompt3", prompt.requiredCapabilities(), 
            ESTIMATED_TOKENS, prompt.maxCostPerKToken(), LATENCY_MILLIS);

        Prompt fourthPrompt = new Prompt("Prompt4", Set.of(Capability.AUDIO),
            ESTIMATED_TOKENS, prompt.maxCostPerKToken(), LATENCY_MILLIS);

        BatchAssignment result = orchestrator.routeBatch(List.of(prompt, 
            secondPrompt, thirdPrompt, fourthPrompt), strategy);

        assertEquals(Map.of("Prompt1", modelA.id(), "Prompt2", modelA.id(),
            "Prompt3", modelB.id()), result.promptToModel());

        assertEquals(List.of("Prompt4"), result.unassignedPromptIds());
        assertEquals(1.0 + 1.0 / 3.0, result.totalScore(), DELTA);
    }

    @Test
    void testAnalyzeCapabilityGapsWithNullPrompts() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.analyzeCapabilityGaps(null, 1));
    }

    @Test
    void testAnalyzeCapabilityGapsWithNullPromptElement() {
        List<Prompt> prompts = Arrays.asList(prompt, null);

        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.analyzeCapabilityGaps(prompts, 1));
    }

    @Test
    void testAnalyzeCapabilityGapsWithInvalidLimit() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.analyzeCapabilityGaps(
            List.of(prompt), 0));
    }

    @Test
    void testAnalyzeCapabilityGapsSuccessfully() {
        orchestrator.registerModel(modelA);
        orchestrator.registerModel(modelB);

        Prompt visionPrompt = new Prompt("Prompt2",
            Set.of(Capability.CODING, Capability.VISION),
            ESTIMATED_TOKENS, prompt.maxCostPerKToken(),
            LATENCY_MILLIS);

        List<CapabilityGap> result =
            orchestrator.analyzeCapabilityGaps(List.of(prompt, visionPrompt), 1);

        assertEquals(List.of(new CapabilityGap(Capability.VISION, 1)), result);
    }

    @Test
    void testGetFleetStatisticsWithNullPrompts() {
        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.getFleetStatistics(null));
    }

    @Test
    void testGetFleetStatisticsWithNullPromptElement() {
        List<Prompt> prompts = Arrays.asList(prompt, null);

        assertThrows(IllegalArgumentException.class,
            () -> orchestrator.getFleetStatistics(prompts));
    }

    @Test
    void testGetFleetStatisticsSuccessfully() {
        orchestrator.registerModel(modelA);
        orchestrator.registerModel(modelB);
        orchestrator.registerModel(modelC);

        FleetStatistics result = orchestrator.getFleetStatistics(List.of(prompt));

        assertEquals(3, result.totalModels());
        assertEquals(Capability.CODING, result.mostCommonCapability());
        assertEquals(Capability.CODING, result.mostDemandedCapability());
        assertEquals(modelA.id(), result.cheapestModelId());
        assertEquals(100.0, result.averageContextWindow(), DELTA);
    }

    @Test
    void testRouteBatchOptimalIsUnsupported() {
        assertThrows(UnsupportedOperationException.class,
            () -> orchestrator.routeBatchOptimal(List.of(prompt), strategy));
    }
}
