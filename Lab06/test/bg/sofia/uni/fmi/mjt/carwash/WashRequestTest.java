package bg.sofia.uni.fmi.mjt.carwash;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;

class WashRequestTest  {
    private static final Vehicle VEHICLE = new Vehicle("A1234KM", VehicleType.CAR);
    private static final WashPlan PLAN = new WashPlan("Basic", 100, List.of(WashStep.RINSE, WashStep.DRY));

    @Test 
    void testConstructorWashRequestWithNullVehicle() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashRequest(null, PLAN));
    }

    @Test 
    void testConstructorWashRequestWithNullPlan() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashRequest(VEHICLE, null));
    }

    @Test 
    void testConstructorRetainsVehicleAndPlan() {
        WashRequest request = new WashRequest(VEHICLE, PLAN);

        assertSame(VEHICLE, request.vehicle());
        assertSame(PLAN, request.plan());
    }
}
