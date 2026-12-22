package bg.sofia.uni.fmi.mjt.carwash;

import java.util.List;

import bg.sofia.uni.fmi.mjt.carwash.controller.InMemoryWashController;
import bg.sofia.uni.fmi.mjt.carwash.controller.WashController;
import bg.sofia.uni.fmi.mjt.carwash.controller.WashSupplies;
import bg.sofia.uni.fmi.mjt.carwash.exception.WashUnavailableException;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashPlan;
import bg.sofia.uni.fmi.mjt.carwash.plan.WashStep;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.carwash.vehicle.VehicleType;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.BasicWashPackage;
import bg.sofia.uni.fmi.mjt.carwash.washpackage.WashPackage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.any;

class CarWashStationTest {

    private static final int INITIAL_CREDIT = 2000;
    private static final int ADDITIONAL_CREDIT = 500;
    private static final int PLAN_PRICE = 600;
    private static final int INSUFFICIENT_CREDIT = 100;
    private static final int DOUBLE_RINSE_WATER = 30;

    private static final Vehicle CAR =
        new Vehicle("A1234AB", VehicleType.CAR);

    private static final Vehicle VAN =
        new Vehicle("A5678AB", VehicleType.VAN);

    private static final WashPlan PLAN =
        new WashPlan("Basic", PLAN_PRICE,
            List.of(WashStep.SHAMPOO, WashStep.RINSE));

    private static final WashRequest REQUEST =
        new WashRequest(CAR, PLAN);

    private WashController controller;
    private WashPackage washPackage;
    private CarWashStation station;

    @BeforeEach
    void setUp() {
        controller = mock(WashController.class);
        washPackage = mock(WashPackage.class);

        station = new CarWashStation(INITIAL_CREDIT, controller);
    }

    @Test 
    void testConstructorWithNegativeCredit() {
        assertThrows(IllegalArgumentException.class,
            () -> new CarWashStation(-1, controller));
    }

    @Test
    void testConstructorWithZeroCredit() {
        CarWashStation emptyStation = new CarWashStation(0, controller);

        assertEquals(0, emptyStation.getCreditCents());
        assertTrue(emptyStation.getAcceptedWashes().isEmpty());

        verifyNoInteractions(controller);
    }

    @Test 
    void testConstructorWithNullController() {
        assertThrows(IllegalArgumentException.class,
            () -> new CarWashStation(INITIAL_CREDIT, null));
    }

    @Test 
    void testConstructorInitializesState() {
        assertEquals(INITIAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());

        verifyNoInteractions(controller);
    }

    @Test 
    void addCreditWithValidAmount() {
        station.addCredit(ADDITIONAL_CREDIT);

        assertEquals(INITIAL_CREDIT + ADDITIONAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());
        verifyNoInteractions(controller);
    }

    @Test
    void testAddCreditWithNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
            () -> station.addCredit(-1));

        assertEquals(INITIAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());

        verifyNoInteractions(controller);
    }

    @Test
    void testAddCreditWithZeroAmount() {
        assertThrows(IllegalArgumentException.class,
            () -> station.addCredit(0));

        assertEquals(INITIAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());

        verifyNoInteractions(controller);
    }

    @Test 
    void testRequestWashWithNullVehicle() {
        assertThrows(IllegalArgumentException.class,
            () -> station.requestWash(null, washPackage));

        assertEquals(INITIAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());

        verifyNoInteractions(controller);
    }

    @Test
    void testRequestWashWithNullPackage() {
        assertThrows(IllegalArgumentException.class,
            () -> station.requestWash(CAR, null));

        assertEquals(INITIAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());

        verifyNoInteractions(controller);
    }

    @Test 
    void testRequestWashWithUnsupportedVehicle() {
        WashPackage basicPackage = new BasicWashPackage();

        assertFalse(station.requestWash(VAN, basicPackage));

        assertEquals(INITIAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());

        verifyNoInteractions(controller);
    }

    @Test 
    void testRequestWashWithInsufficientCredit() {
        CarWashStation lowCreditStation = new CarWashStation(INSUFFICIENT_CREDIT, controller);

        when(washPackage.createPlan(CAR)).thenReturn(PLAN);

        assertFalse(lowCreditStation.requestWash(CAR, washPackage));
        assertEquals(INSUFFICIENT_CREDIT, lowCreditStation.getCreditCents());
        assertTrue(lowCreditStation.getAcceptedWashes().isEmpty());

        verifyNoInteractions(controller);
    }

    @Test 
    void testRequestWhenAccepted() {
        when(washPackage.createPlan(CAR)).thenReturn(PLAN);
        when(controller.submit(REQUEST)).thenReturn(true);

        assertTrue(station.requestWash(CAR, washPackage));
        assertEquals(INITIAL_CREDIT - PLAN_PRICE, station.getCreditCents());
        assertEquals(List.of(REQUEST), station.getAcceptedWashes());

        verify(controller).submit(REQUEST);
    }

    @Test 
    void testRequestWashWhenRefused() {
        when(washPackage.createPlan(CAR)).thenReturn(PLAN);
        when(controller.submit(REQUEST)).thenReturn(false);

        assertFalse(station.requestWash(CAR, washPackage));

        assertEquals(INITIAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());

        verify(controller).submit(REQUEST);
    }

    @Test
    void testRequestWashRepeatedStepsSupplies() {
        InMemoryWashController realController = new InMemoryWashController(
            new WashSupplies(DOUBLE_RINSE_WATER, 0, 0));

        CarWashStation realStation = new CarWashStation(INITIAL_CREDIT, realController);

        WashPlan repeatedPlan = new WashPlan("Custom", PLAN_PRICE,
            List.of(WashStep.RINSE, WashStep.RINSE));

        when(washPackage.createPlan(CAR)).thenReturn(repeatedPlan);

        assertTrue(realStation.requestWash(CAR, washPackage));

        assertEquals(new WashSupplies(0, 0, 0),
            realController.getSupplies());

        assertEquals(INITIAL_CREDIT - PLAN_PRICE,
            realStation.getCreditCents());
    }

    @Test 
    void testRequestWashWhenControllerFails() {
        WashUnavailableException exception =
            new WashUnavailableException("Controller unavailable");
        
        when(washPackage.createPlan(CAR)).thenReturn(PLAN);
        when(controller.submit(REQUEST)).thenThrow(exception);

        WashUnavailableException thrown = assertThrows(WashUnavailableException.class,
            () -> station.requestWash(CAR, washPackage));
        
        assertSame(exception, thrown);
        assertEquals(INITIAL_CREDIT, station.getCreditCents());
        assertTrue(station.getAcceptedWashes().isEmpty());
    }

    @Test 
    void testGetAcceptedWashesIsUnmodifiable() {
        when(washPackage.createPlan(CAR)).thenReturn(PLAN);
        when(controller.submit(REQUEST)).thenReturn(true);

        station.requestWash(CAR, washPackage);
        List<WashRequest> history = station.getAcceptedWashes();

        assertThrows(UnsupportedOperationException.class,
            () -> history.add(REQUEST));
    }

    @Test 
    void testGetAcceptedWashesReturnsSnapshot() {
        when(washPackage.createPlan(CAR)).thenReturn(PLAN);
        when(controller.submit(REQUEST)).thenReturn(true);

        station.requestWash(CAR, washPackage);
        List<WashRequest> snapshot = station.getAcceptedWashes();

        station.requestWash(CAR, washPackage);

        assertEquals(List.of(REQUEST), snapshot);

        assertEquals(List.of(REQUEST, REQUEST), station.getAcceptedWashes());
    }

    @Test
    void testRepeatedRequestsAreRecordedSeparately() {
        when(washPackage.createPlan(CAR)).thenReturn(PLAN);
        when(controller.submit(REQUEST)).thenReturn(true);

        assertTrue(station.requestWash(CAR, washPackage));
        assertTrue(station.requestWash(CAR, washPackage));

        assertEquals(List.of(REQUEST, REQUEST), station.getAcceptedWashes());
        assertEquals(INITIAL_CREDIT - PLAN_PRICE - PLAN_PRICE, station.getCreditCents());
    }

    @Test
    void testGetAcceptedWashesPreservesSubmissionOrder() {
        Vehicle anotherCar = new Vehicle("A9999KM", VehicleType.CAR);
        WashRequest secondRequest = new WashRequest(anotherCar, PLAN);

        when(washPackage.createPlan(CAR)).thenReturn(PLAN);
        when(washPackage.createPlan(anotherCar)).thenReturn(PLAN);

        when(controller.submit(any(WashRequest.class))).thenReturn(true);

        station.requestWash(CAR, washPackage);
        station.requestWash(anotherCar, washPackage);

        assertEquals(List.of(REQUEST, secondRequest), station.getAcceptedWashes());
    }
}