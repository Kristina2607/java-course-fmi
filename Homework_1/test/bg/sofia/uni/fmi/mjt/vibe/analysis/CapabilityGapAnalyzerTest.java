package bg.sofia.uni.fmi.mjt.vibe.analysis;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class CapabilityGapAnalyzerTest {
    private static final int LATENCY_MILLIS = 1000;
    private static final int CONTEXT_TOKENS = 100;
    private static final int ESTIMATED_TOKENS = 50;
    private static final double QUALITY_SCORE = 0.8;
    private static final int CAPACITY = 2;
    private static final int LIMIT = 10;

    private Model model;

    @BeforeEach
    void setUp() {
        model = new Model("Model1", Set.of(Capability.CODING),
            new BigDecimal("1"), LATENCY_MILLIS, CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY);
    }

    private Prompt createPrompt(String id, Set<Capability> capabilities) {

        return new Prompt(id, capabilities, ESTIMATED_TOKENS,
            new BigDecimal("5"), LATENCY_MILLIS);
    }
 
    @Test
    void testAnalyzeWithNoModels() {
        Prompt prompt = createPrompt("Prompt1", Set.of(Capability.VISION));

        List<CapabilityGap> result = CapabilityGapAnalyzer.analyze(
            List.of(), List.of(prompt), LIMIT);
        assertTrue(result.isEmpty());
    }
 
    @Test
    void testAnalyzeWithTwoMissingCapabilities() {
        Prompt prompt = createPrompt("Prompt1", Set.of(Capability.CODING, 
            Capability.VISION, Capability.AUDIO));

        List<CapabilityGap> result = CapabilityGapAnalyzer.analyze(
            List.of(model), List.of(prompt), LIMIT);
        assertTrue(result.isEmpty());
    }

    @Test
    void testAnalyzeWithUnmetResourceConstraints() {
        Prompt prompt = new Prompt("Prompt1", Set.of(Capability.CODING, Capability.VISION), 
            CONTEXT_TOKENS + 1, new BigDecimal("5"), LATENCY_MILLIS);

        List<CapabilityGap> result = CapabilityGapAnalyzer.analyze(
            List.of(model), List.of(prompt), LIMIT);
        assertTrue(result.isEmpty());
    }

    @Test
    void testAnalyzeWithCapabilityPresentInFleet() {
        Model visionModel = new Model("Model2", Set.of(Capability.VISION),
            BigDecimal.ONE, LATENCY_MILLIS, CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY);

        Prompt prompt = createPrompt("Prompt1", Set.of(Capability.CODING, Capability.VISION));

        List<CapabilityGap> result = CapabilityGapAnalyzer.analyze(
            List.of(model, visionModel), List.of(prompt), LIMIT);
        assertTrue(result.isEmpty());
    }

    @Test
    void testAnalyzeReturnsSortedGaps() {
        Prompt first = createPrompt("Prompt1", Set.of(Capability.VISION));
        Prompt second = createPrompt("Prompt2", Set.of(Capability.AUDIO));
        Prompt third = createPrompt("Prompt3", Set.of(Capability.FUNCTION_CALLING));
        Prompt fourth = createPrompt("Prompt4", Set.of(Capability.FUNCTION_CALLING));

        List<CapabilityGap> result = CapabilityGapAnalyzer.analyze(
            List.of(model), List.of(first, second, third, fourth), LIMIT);

        assertEquals(List.of(
            new CapabilityGap(Capability.FUNCTION_CALLING, 2),
            new CapabilityGap(Capability.VISION, 1),
            new CapabilityGap(Capability.AUDIO, 1)), result);
    }

    @Test
    void testAnalyzeRespectsLimit() {
        Prompt first = createPrompt("Prompt1", Set.of(Capability.VISION));
        Prompt second = createPrompt("Prompt2", Set.of(Capability.AUDIO));

        List<CapabilityGap> result = CapabilityGapAnalyzer.analyze(
            List.of(model), List.of(first, second), 1);

        assertEquals(List.of(new CapabilityGap(Capability.VISION, 1)), result);
    }

    @Test
    void testAnalyzeReturnsUnmodifiableList() {
        Prompt prompt = createPrompt("Prompt1", Set.of(Capability.VISION));

        List<CapabilityGap> result = CapabilityGapAnalyzer.analyze(
            List.of(model), List.of(prompt), LIMIT);

        assertThrows(UnsupportedOperationException.class,
            () -> result.add(new CapabilityGap(Capability.AUDIO, 1)));
    }
}
