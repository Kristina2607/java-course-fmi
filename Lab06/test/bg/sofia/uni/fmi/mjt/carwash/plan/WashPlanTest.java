package bg.sofia.uni.fmi.mjt.carwash.plan;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class WashPlanTest {
    private static final String PACKAGE_NAME = "Basic";
    private static final int PRICE_CENTS = 200;
    private static final List<WashStep> STEPS = List.of(WashStep.RINSE, WashStep.WAX);

    @Test 
    void testConstructorWithValidArguments() {
        WashPlan plan = new WashPlan(PACKAGE_NAME, PRICE_CENTS, STEPS);
        assertEquals(PACKAGE_NAME, plan.packageName());
        assertEquals(PRICE_CENTS, plan.priceCents());
        assertEquals(STEPS, plan.steps());
    }

    @Test 
    void testConstructorPreservesStepsOrder() {
        List<WashStep> orderedSteps = List.of(
            WashStep.PREWASH,
            WashStep.SHAMPOO,
            WashStep.RINSE,
            WashStep.DRY);

        WashPlan plan = new WashPlan(PACKAGE_NAME, PRICE_CENTS, orderedSteps);
        assertEquals(orderedSteps, plan.steps());  
    }

    @Test 
    void testConstructorAllowsRepeatedSteps() {
        List<WashStep> repeatedSteps = List.of(
            WashStep.PREWASH,
            WashStep.RINSE,
            WashStep.RINSE);

        WashPlan plan = new WashPlan(PACKAGE_NAME, PRICE_CENTS, repeatedSteps);
        assertEquals(repeatedSteps, plan.steps());  
    }

    @Test 
    void testConstructorWithNullPackageName() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan(null, PRICE_CENTS, STEPS));
    }
    
    @Test 
    void testConstructorWithBlankPackageName() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan(" ", PRICE_CENTS, STEPS));
    }

    @Test
    void testConstructorWithNullPrice() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan(PACKAGE_NAME, -1, STEPS));
    }

    @Test
    void testConstructorWithZeroPrice() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan(PACKAGE_NAME, 0, STEPS));
    }

    @Test 
    void testConstructorWithNullSteps() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan(PACKAGE_NAME, PRICE_CENTS, null));
    }

    @Test
    void testConstructorWithEmptySteps() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan(PACKAGE_NAME, PRICE_CENTS, List.of()));
    }

    @Test 
    void testConstructorWithNullStep() {
        List<WashStep> invalidSteps = Arrays.asList(WashStep.RINSE, null);
        assertThrows(IllegalArgumentException.class,
            () -> new WashPlan(PACKAGE_NAME, PRICE_CENTS, invalidSteps));
    }

    @Test 
    void testStepsAreUnmodifiable() {
        List<WashStep> originalSteps = new ArrayList<>(STEPS);
        WashPlan plan = new WashPlan(PACKAGE_NAME, PRICE_CENTS, originalSteps);

        assertThrows(UnsupportedOperationException.class,
            () -> plan.steps().add(WashStep.RINSE));
    }

    @Test 
    void testConstructorMakesDefensiveCopy() {
        List<WashStep> originalSteps = new ArrayList<>(STEPS);
        WashPlan plan = new WashPlan(PACKAGE_NAME, PRICE_CENTS, originalSteps);
        originalSteps.clear();
        assertEquals(STEPS, plan.steps());
    }

}
