package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.Set;
import java.math.BigDecimal;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PromptTest {
    private static final String ID = "Prompt1";
    private static final Set<Capability> REQUIRED_CAPABILITIES = Set.of(Capability.CODING, Capability.VISION);
    private static final BigDecimal MAX_COST_PERK_TOKEN = new BigDecimal("5");
    private static final int ESTIMATED_TOKENS = 10;
    private static final int MAX_LATENCY_MILLIS = 20;

    private Prompt prompt;

    @BeforeEach 
    void setUp() {
        prompt = new Prompt(ID, REQUIRED_CAPABILITIES, ESTIMATED_TOKENS, 
            MAX_COST_PERK_TOKEN, MAX_LATENCY_MILLIS);
    }

    @Test
    void testConstructorWithNullId() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(null, REQUIRED_CAPABILITIES, ESTIMATED_TOKENS, 
            MAX_COST_PERK_TOKEN, MAX_LATENCY_MILLIS));
    }

    @Test
    void testConstructorWithBlankId() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(" ", REQUIRED_CAPABILITIES, ESTIMATED_TOKENS, 
            MAX_COST_PERK_TOKEN, MAX_LATENCY_MILLIS));
    }

    @Test
    void testConstructorWithZeroTokens() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(ID, REQUIRED_CAPABILITIES, 0, 
            MAX_COST_PERK_TOKEN, MAX_LATENCY_MILLIS));
    }

    @Test
    void testConstructorWithNullCapabilities() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(ID, null, ESTIMATED_TOKENS, 
            MAX_COST_PERK_TOKEN, MAX_LATENCY_MILLIS));
    }

    @Test
    void testConstructorWithEmptyCapabilities() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(ID, Set.of(), ESTIMATED_TOKENS, 
            MAX_COST_PERK_TOKEN, MAX_LATENCY_MILLIS));
    }

    @Test
    void testConstructorWithNegativeMaxLatency() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(ID, REQUIRED_CAPABILITIES, ESTIMATED_TOKENS, 
            MAX_COST_PERK_TOKEN, -1));
    }

    @Test
    void testConstructorWithNullMaxCost() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(ID, REQUIRED_CAPABILITIES, ESTIMATED_TOKENS, 
            null, MAX_LATENCY_MILLIS));
    }

    @Test
    void testConstructorWithNegativeMaxCost() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(ID, REQUIRED_CAPABILITIES, ESTIMATED_TOKENS, 
                new BigDecimal("-2"), MAX_LATENCY_MILLIS));
    }

    @Test
    void testConstructorReturnsDefensiveCopy() {
        Set<Capability> original = new HashSet<>(REQUIRED_CAPABILITIES);
        Prompt promptWithMutableSet = new Prompt(ID, original,
            ESTIMATED_TOKENS, MAX_COST_PERK_TOKEN, MAX_LATENCY_MILLIS);

        original.clear();
        assertEquals(promptWithMutableSet.requiredCapabilities(),
            prompt.requiredCapabilities(), "Changes to original set should not affect the prompt");
    }

    @Test 
    void testConstructorRequiredCapabilitiesAreUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
            () -> prompt.requiredCapabilities().add(Capability.AUDIO));
    }

    @Test 
    void testConstructorWithValidParameters() {
        assertEquals(ID, prompt.id());
        assertEquals(REQUIRED_CAPABILITIES, prompt.requiredCapabilities());
        assertEquals(MAX_COST_PERK_TOKEN, prompt.maxCostPerKToken());
        assertEquals(MAX_LATENCY_MILLIS, prompt.maxLatencyMillis());
        assertEquals(ESTIMATED_TOKENS, prompt.estimatedTokens());
    }
}
