package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.HashSet;
import java.util.Set;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ModelTest {
    private static final String ID = "Model1";
    private static final Set<Capability> CAPABILITIES = Set.of(Capability.CODING, Capability.VISION);
    private static final BigDecimal COST_PERK_TOKEN = new BigDecimal("5");
    private static final int LATENCY_MILLIS = 10;
    private static final int CONTEXT_TOKENS = 10;
    private static final double QUALITY_SCORE = 0.3;
    private static final int CAPACITY = 4;

    private Model model;

    @BeforeEach 
    void setUp() {
        model = new Model(ID, CAPABILITIES, COST_PERK_TOKEN, 
            LATENCY_MILLIS, CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY);
    }

    @Test 
    void testEqualsWithSameId() {
        Model other = new Model(ID, Set.of(Capability.AUDIO),
            BigDecimal.ZERO, 0, CONTEXT_TOKENS, 1.0, CAPACITY);

        assertEquals(model, other);
    }

    @Test 
    void testEqualsWithDifferentId() {
        Model other = new Model("Model2", CAPABILITIES,
            BigDecimal.ZERO, LATENCY_MILLIS, CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY);

        assertNotEquals(model, other);
    }

    @Test
    void testHashCodeWithSameId() {
        Model other = new Model(ID, Set.of(Capability.AUDIO),
            BigDecimal.ZERO, 0, CONTEXT_TOKENS, 1.0, CAPACITY);

        assertEquals(model.hashCode(), other.hashCode());
    }

    @Test
    void testConstructorWithNullId() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(null, CAPABILITIES, COST_PERK_TOKEN, LATENCY_MILLIS, 
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY));
    }

    @Test
    void testConstructorWithBlankId() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(" ", CAPABILITIES, COST_PERK_TOKEN, LATENCY_MILLIS, 
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY));
    }

    @Test
    void testConstructorWithNegativeTokens() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, CAPABILITIES, COST_PERK_TOKEN, LATENCY_MILLIS, 
            -1, QUALITY_SCORE, CAPACITY));
    }

    @Test
    void testConstructorWithNullCapabilities() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, null, COST_PERK_TOKEN, LATENCY_MILLIS, 
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY));
    }

    @Test
    void testConstructorWithEmptyCapabilities() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, Set.of(), COST_PERK_TOKEN, LATENCY_MILLIS, 
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY));
    }

    @Test
    void testConstructorWithNegativeLatency() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, CAPABILITIES, COST_PERK_TOKEN, -1, 
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY));
    }

    @Test
    void testConstructorWithNegativeScore() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, CAPABILITIES, COST_PERK_TOKEN, LATENCY_MILLIS, 
            CONTEXT_TOKENS, -1.0, CAPACITY));
    }
    
    @Test
    void testConstructorWithMoreThanOneScore() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, CAPABILITIES, COST_PERK_TOKEN, LATENCY_MILLIS, 
            CONTEXT_TOKENS, 2.0, CAPACITY));
    }

    @Test
    void testConstructorWithNullCost() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, CAPABILITIES, null, LATENCY_MILLIS, 
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY));
    }

    @Test
    void testConstructorWithNegativeCost() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, CAPABILITIES, new BigDecimal("-2"), LATENCY_MILLIS, 
            CONTEXT_TOKENS, QUALITY_SCORE, CAPACITY));
    }

    @Test
    void testConstructorWithZeroCapacity() {
        assertThrows(IllegalArgumentException.class,
            () -> new Model(ID, CAPABILITIES, COST_PERK_TOKEN, LATENCY_MILLIS, 
            CONTEXT_TOKENS, QUALITY_SCORE, 0));
    }

    @Test
    void testConstructorReturnsDefensiveCopy() {
        Set<Capability> original = new HashSet<>(CAPABILITIES);

        original.clear();
        assertEquals(CAPABILITIES, model.capabilities(),
            "Changes to original set should not affect the model");
    }

    @Test 
    void testCapabilitiesAreUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
            () -> model.capabilities().add(Capability.AUDIO));
    }

    @Test 
    void testConstructorWithValidParameters() {
        assertEquals(ID, model.id());
        assertEquals(CAPABILITIES, model.capabilities());
        assertEquals(COST_PERK_TOKEN, model.costPerKToken());
        assertEquals(LATENCY_MILLIS, model.latencyMillis());
        assertEquals(CONTEXT_TOKENS, model.contextWindowTokens());
        assertEquals(QUALITY_SCORE, model.qualityScore());
        assertEquals(CAPACITY, model.capacity());
    }

    @Test
    void isEligibleWithValidPrompt() {
        Prompt prompt = new Prompt("Prompt1", CAPABILITIES,
            CONTEXT_TOKENS, COST_PERK_TOKEN, LATENCY_MILLIS);

        assertTrue(model.isEligible(prompt));
    }

    @Test 
    void testIsEligibleWithMissingCapability() {
        Prompt prompt = new Prompt("Prompt1",
            Set.of(Capability.CODING, Capability.REASONING),
            CONTEXT_TOKENS, COST_PERK_TOKEN, LATENCY_MILLIS);

        assertFalse(model.isEligible(prompt));
    }

    @Test 
    void testIsEligibleWithInsufficientContextWindow() {
        Prompt prompt = new Prompt("Prompt1", CAPABILITIES,
            CONTEXT_TOKENS + 1, COST_PERK_TOKEN, LATENCY_MILLIS);
        
        assertFalse(model.isEligible(prompt));
    }

    @Test 
    void testIsEligibleWithMoreExpensiveCost() {
        Prompt prompt = new Prompt("Prompt1", CAPABILITIES,
            CONTEXT_TOKENS, COST_PERK_TOKEN.subtract(BigDecimal.ONE), 
            LATENCY_MILLIS);
        
        assertFalse(model.isEligible(prompt));
    }

    @Test 
    void testIsEligibleWithBiggerLatency() {
        Prompt prompt = new Prompt("Prompt1", CAPABILITIES,
            CONTEXT_TOKENS, COST_PERK_TOKEN, LATENCY_MILLIS - 1);
        
        assertFalse(model.isEligible(prompt));
    }

    @Test 
    void testMeetsResourcesConsraintsWithMissingCapability() {
        Prompt prompt = new Prompt("Prompt1",
            Set.of(Capability.AUDIO), CONTEXT_TOKENS,
            COST_PERK_TOKEN, LATENCY_MILLIS);
        
        assertTrue(model.meetsResourceConstraints(prompt));
    }
}
