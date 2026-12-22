package bg.sofia.uni.fmi.mjt.carwash.washpackage;

import java.util.List;

import bg.sofia.uni.fmi.mjt.carwash.exception.UnsupportedVehicleException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class VanWashPackageTest {
    private static final String PACKAGE_NAME = "Van";
    private static final int PRICE_CENTS = 1500;

    private static final Vehicle CAR =
        new Vehicle("A1234AB", VehicleType.CAR);

    private static final Vehicle VAN =
        new Vehicle("A5678AB", VehicleType.VAN);

    private static final List<WashStep> EXPECTED_STEPS =
        List.of(WashStep.PREWASH, WashStep.SHAMPOO, WashStep.RINSE, WashStep.DRY);

    private final VanWashPackage washPackage = new VanWashPackage();

    @Test
    void testCreatePlanWithNullVehicle() {
        assertThrows(IllegalArgumentException.class,
            () -> washPackage.createPlan(null));
    }

    @Test
    void testCreatePlanWithUnsupportedVehicle() {
        assertThrows(UnsupportedVehicleException.class,
            () -> washPackage.createPlan(CAR));
    }

    @Test
    void testCreatePlanWithSupportedVehicle() {
        WashPlan plan = washPackage.createPlan(VAN);

        assertNotNull(plan);
        assertEquals(PACKAGE_NAME, plan.packageName());
        assertEquals(PRICE_CENTS, plan.priceCents());
        assertEquals(EXPECTED_STEPS, plan.steps());
    }

    @Test
    void testCreatePlanReturnsUniquePlan() {
        WashPlan first = washPackage.createPlan(VAN);
        WashPlan second = washPackage.createPlan(VAN);

        assertNotSame(first, second);
    }

    @Test
    void testCreatePlanReturnsImmutablePlan() {
        WashPlan plan = washPackage.createPlan(VAN);

        assertThrows(UnsupportedOperationException.class,
            () -> plan.steps().add(WashStep.WAX));
    }

    @Test
    void testCreatePlanWithRepeatedInvocations() {
        WashPlan first = washPackage.createPlan(VAN);
        WashPlan second = washPackage.createPlan(VAN);

        assertEquals(EXPECTED_STEPS, first.steps());
        assertEquals(EXPECTED_STEPS, second.steps());
        assertEquals(first, second);
    }
}
