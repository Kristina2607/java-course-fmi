package bg.sofia.uni.fmi.mjt.carwash.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class VehicleTest {

    private static final String REG_NUMBER = "A1234KM";
    
    @Test 
    void testConstructorWithValidArguments() {
        Vehicle vehicle = new Vehicle(REG_NUMBER, VehicleType.CAR);

        assertEquals(REG_NUMBER, vehicle.registrationNumber());
        assertEquals(VehicleType.CAR, vehicle.type());
    }

    @Test 
    void testConstructorWithNullRegNumber() {
        assertThrows(IllegalArgumentException.class,
            () -> new Vehicle(null, VehicleType.CAR));
    }

    @Test 
    void testConstructorBlankRegNumber() {
        assertThrows(IllegalArgumentException.class,
            () -> new Vehicle(" ", VehicleType.VAN));
    }

    @Test 
    void testConstructorWithNullType() {
        assertThrows(IllegalArgumentException.class,
            () -> new Vehicle(REG_NUMBER, null));
    }

    @Test 
    void testConstructorPreservesRegNumber() {
        String regNumber = " ca 1234 ab";
        Vehicle vehicle = new Vehicle(regNumber, VehicleType.CAR);
        assertEquals(regNumber, vehicle.registrationNumber());
    }

    @Test 
    void testConstructorAllowsNonStandardRegistrationNumber() {
        String regNumber = "abc-123";
        Vehicle vehicle = new Vehicle(regNumber, VehicleType.VAN);

        assertEquals(regNumber, vehicle.registrationNumber());
    }
}

