package bg.sofia.uni.fmi.mjt.carwash.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.carwash.WashRequest;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;

class InMemoryWashControllerTest {
    private static final int RINSE_WATER = 15;
    private static final int PRICE_CENTS = 600;

    private static final Vehicle CAR = new Vehicle("A1234AB", VehicleType.CAR);
 
    private static final WashSupplies INITIAL_SUPPLIES = new WashSupplies(100, 200, 300);
    private static final WashPlan REPEATED_PLAN = new WashPlan("Custom",
        PRICE_CENTS, List.of(WashStep.RINSE, WashStep.RINSE));
    private static final WashRequest REPEATED_REQUEST = new WashRequest(CAR, REPEATED_PLAN);
    
    private InMemoryWashController controller;

    @BeforeEach
    void setUp() {
        controller = new InMemoryWashController(INITIAL_SUPPLIES);
    }

    @Test
    void testConstructorWithNullSupplies() {
        assertThrows(IllegalArgumentException.class,
            () -> new InMemoryWashController(null));
    }

    @Test
    void testConstructorInitializesSupplies() {
        assertEquals(INITIAL_SUPPLIES, controller.getSupplies());
    }

    @Test
    void testConstructorInitializesEmptyHistory() {
        assertTrue(controller.getAcceptedWashes().isEmpty());
    }

    @Test
    void testSubmitWithNullRequests() {
        assertThrows(IllegalArgumentException.class,
            () -> controller.submit(null));
    }

    @Test 
    void testSubmitWhenNotOperational() {
        controller.setOperational(false);

        assertThrows(WashUnavailableException.class,
            () -> controller.submit(REPEATED_REQUEST));
        
        assertEquals(INITIAL_SUPPLIES, controller.getSupplies());

        assertTrue(controller.getAcceptedWashes().isEmpty());
    }

    @Test
    void testSubmitNullRequestWhenNotOperational() {
        controller.setOperational(false);

        assertThrows(IllegalArgumentException.class,
            () -> controller.submit(null));
    }

    @Test 
    void testSubmitRepeatedStepsConsumeResourcesTwice() {
        assertTrue(controller.submit(REPEATED_REQUEST));

        assertEquals(new WashSupplies(70, 200, 300),
            controller.getSupplies());

        assertEquals(List.of(REPEATED_REQUEST),
            controller.getAcceptedWashes());
    }

    @Test 
    void testSubmitRepeatedStepsWithInsufficientSupplies() {
        WashSupplies insuffSupplies = new WashSupplies(RINSE_WATER, 0, 0);
        controller = new InMemoryWashController(insuffSupplies);

        assertFalse(controller.submit(REPEATED_REQUEST));

        assertEquals(insuffSupplies, controller.getSupplies());

        assertTrue(controller.getAcceptedWashes().isEmpty());
    }

    @Test
    void testRefillWithNullSupplies() {
        assertThrows(IllegalArgumentException.class,
            () -> controller.refill(null));
    }

    @Test
    void testRefillIncreaseSupplies() {
        controller.refill(new WashSupplies(10, 20, 30));
        assertEquals(new WashSupplies(110, 220, 330),
            controller.getSupplies());
    }

    @Test
    void testSetOperationalTrue() {
        controller.setOperational(false);
        controller.setOperational(true);

        assertTrue(controller.submit(REPEATED_REQUEST));
    }

    @Test
    void testGetSuppliesReturnsSnapshot() {
        WashSupplies snapshot = controller.getSupplies();
        controller.submit(REPEATED_REQUEST);

        assertEquals(INITIAL_SUPPLIES, snapshot);

        assertEquals(new WashSupplies(70, 200, 300),
            controller.getSupplies());
    }

    @Test
    void testGetAcceptedWashesReturnsSnapshot() {
        assertTrue(controller.submit(REPEATED_REQUEST));
        List<WashRequest> snapshot = controller.getAcceptedWashes();

        assertTrue(controller.submit(REPEATED_REQUEST));

        assertEquals(List.of(REPEATED_REQUEST), snapshot);

        assertEquals(List.of(REPEATED_REQUEST, REPEATED_REQUEST),
            controller.getAcceptedWashes());
    }

    @Test
    void testGetAcceptedWashesIsUnmodifiable() {
        assertTrue(controller.submit(REPEATED_REQUEST));

        assertThrows(UnsupportedOperationException.class,
            () -> controller.getAcceptedWashes().add(REPEATED_REQUEST));
    }
}
