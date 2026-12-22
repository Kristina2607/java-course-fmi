package bg.sofia.uni.fmi.mjt.vibe.entity;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class FleetStatisticsTest {
    private static final int TOTAL_MODELS = 3;
 
    private static final Capability MOST_COMMON_CAPABILITY =
        Capability.CODING;
 
    private static final Capability MOST_DEMANDED_CAPABILITY =
        Capability.VISION;
 
    private static final String CHEAPEST_MODEL_ID = "Model1";
 
    private static final double AVERAGE_CONTEXT_WINDOW = 1500.0;
 
    @Test
    void testConstructorWithNegativeTotalModels() {
        assertThrows(IllegalArgumentException.class, 
            () -> new FleetStatistics(-1, MOST_COMMON_CAPABILITY, MOST_DEMANDED_CAPABILITY, 
            CHEAPEST_MODEL_ID, AVERAGE_CONTEXT_WINDOW));
    }
 
    @Test
    void testConstructorWithBlankCheapestModelId() {
        assertThrows(IllegalArgumentException.class, 
            () -> new FleetStatistics(TOTAL_MODELS, MOST_COMMON_CAPABILITY, 
            MOST_DEMANDED_CAPABILITY, " ", AVERAGE_CONTEXT_WINDOW));
    }
 
    @Test
    void testConstructorWithNegativeAverageContextWindow() {
        assertThrows(IllegalArgumentException.class, 
            () -> new FleetStatistics(TOTAL_MODELS,
            MOST_COMMON_CAPABILITY, MOST_DEMANDED_CAPABILITY, CHEAPEST_MODEL_ID, -1));
    }
 
    @Test
    void testConstructorWithNullMFleetStatistics() {
        FleetStatistics result = assertDoesNotThrow(
            () -> new FleetStatistics(TOTAL_MODELS,
            MOST_COMMON_CAPABILITY, null, CHEAPEST_MODEL_ID,
            AVERAGE_CONTEXT_WINDOW));
        assertNull(result.mostDemandedCapability());
    }
 
    @Test
    void testConstructorWithEmptyFleet() {
        FleetStatistics result = new FleetStatistics(0, 
            null, null, null, 0.0);
 
        assertEquals(0, result.totalModels());
        assertNull(result.mostCommonCapability());
        assertNull(result.mostDemandedCapability());
        assertNull(result.cheapestModelId());
        assertEquals(0.0, result.averageContextWindow());
    }
 
    @Test
    void testConstructorWithValidParameters() {
        FleetStatistics obj = new FleetStatistics(TOTAL_MODELS, MOST_COMMON_CAPABILITY, 
            MOST_DEMANDED_CAPABILITY, CHEAPEST_MODEL_ID, AVERAGE_CONTEXT_WINDOW);
        assertEquals(TOTAL_MODELS, obj.totalModels());
        assertEquals(MOST_COMMON_CAPABILITY, obj.mostCommonCapability());
        assertEquals(MOST_DEMANDED_CAPABILITY, obj.mostDemandedCapability());
        assertEquals(CHEAPEST_MODEL_ID, obj.cheapestModelId());
        assertEquals(AVERAGE_CONTEXT_WINDOW, obj.averageContextWindow());
    }
}