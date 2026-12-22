package bg.sofia.uni.fmi.mjt.vibe.analysis;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class FleetStatisticsCalculatorTest {
    private static final int LATENCY_MILLIS = 1000;
    private static final int CONTEXT_TOKENS = 100;
    private static final int ESTIMATED_TOKENS = 50;
    private static final double QUALITY_SCORE = 0.8;
    private static final int CAPACITY = 2;
    private static final double DELTA = 0.000001;

    private Model createModel(String id, Set<Capability> capabilities,
        String cost, int contextTokens) {

        return new Model(id, capabilities, new BigDecimal(cost),
            LATENCY_MILLIS, contextTokens, QUALITY_SCORE, CAPACITY);
    }

    private Prompt createPrompt(String id, Set<Capability> capabilities) {

        return new Prompt(id, capabilities, ESTIMATED_TOKENS,
            new BigDecimal("5"), LATENCY_MILLIS);
    }

    @Test
    void testCalculateWithEmptyFleetAndPrompts() {
        FleetStatistics result = FleetStatisticsCalculator.calculate(List.of(), List.of());

        assertEquals(0, result.totalModels());
        assertNull(result.mostCommonCapability());
        assertNull(result.mostDemandedCapability());
        assertNull(result.cheapestModelId());
        assertEquals(0.0, result.averageContextWindow(), DELTA);
    }

    @Test
    void testCalculateWithNoModels() {
        Prompt prompt = createPrompt("Prompt1", Set.of(Capability.VISION));

        FleetStatistics result = FleetStatisticsCalculator.calculate(List.of(), List.of(prompt));

        assertEquals(0, result.totalModels());
        assertNull(result.mostCommonCapability());
        assertEquals(Capability.VISION, result.mostDemandedCapability());
        assertNull(result.cheapestModelId());
        assertEquals(0.0, result.averageContextWindow(), DELTA);
    }

    @Test
    void testCalculateWithNoObservedPrompts() {
        Model model = createModel("Model1", Set.of(Capability.CODING), "1", CONTEXT_TOKENS);

        FleetStatistics result = FleetStatisticsCalculator.calculate(List.of(model), List.of());

        assertEquals(1, result.totalModels());
        assertEquals(Capability.CODING, result.mostCommonCapability());
        assertNull(result.mostDemandedCapability());
        assertEquals(model.id(), result.cheapestModelId());
        assertEquals(100.0, result.averageContextWindow(), DELTA);
    }   

    @Test
    void testCalculateWithEqualCapabilityCounts() {
        Model modelA = createModel("ModelA", Set.of(Capability.VISION), "1", CONTEXT_TOKENS);
        Model modelB = createModel("ModelB", Set.of(Capability.CODING), "2", CONTEXT_TOKENS);

        Prompt first = createPrompt("Prompt1", Set.of(Capability.VISION));
        Prompt second = createPrompt("Prompt2", Set.of(Capability.CODING));

        FleetStatistics result = FleetStatisticsCalculator.calculate(List.of(modelA, modelB), List.of(first, second));

        assertEquals(Capability.CODING, result.mostCommonCapability());
        assertEquals(Capability.CODING, result.mostDemandedCapability());
    }

    @Test
    void testCalculateWithEqualModelCosts() {
        Model modelA = createModel("ModelA", Set.of(Capability.CODING), "1.0", CONTEXT_TOKENS);
        Model modelB = createModel("ModelB", Set.of(Capability.CODING), "1.00", CONTEXT_TOKENS);

        FleetStatistics result = FleetStatisticsCalculator.calculate(List.of(modelB, modelA), List.of());
        assertEquals(modelA.id(), result.cheapestModelId());
    }

    @Test
    void testCalculateAverageContextWindow() {
        Model modelA = createModel("ModelA", Set.of(Capability.CODING), "1", 100);
        Model modelB = createModel("ModelB", Set.of(Capability.CODING), "2", 201);

        FleetStatistics result = FleetStatisticsCalculator.calculate(List.of(modelA, modelB), List.of());

        assertEquals(150.5, result.averageContextWindow(), DELTA);
    }

    @Test
    void testCalculateMostDemandedCapability() {
        Model model = createModel("Model1", Set.of(Capability.CODING), "1", CONTEXT_TOKENS);
        
        Prompt first = createPrompt("Prompt1", Set.of(Capability.CODING, Capability.VISION));
        Prompt second = createPrompt("Prompt2", Set.of(Capability.VISION));

        FleetStatistics result = FleetStatisticsCalculator.calculate(List.of(model), List.of(first, second));

        assertEquals(Capability.CODING, result.mostCommonCapability());
        assertEquals(Capability.VISION, result.mostDemandedCapability());
    }
}
