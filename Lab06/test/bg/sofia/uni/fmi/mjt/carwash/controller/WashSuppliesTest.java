package bg.sofia.uni.fmi.mjt.carwash.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class WashSuppliesTest {
    
    @Test 
    void testConstructorWithValidAmounts() {
        WashSupplies supplies = new WashSupplies(100, 200, 300);

        assertEquals(100, supplies.waterLitres());
        assertEquals(200, supplies.shampooMl());
        assertEquals(300, supplies.waxMl());
    }

    @Test
    void testConstructorWithZeroAmounts() {
        assertDoesNotThrow(() -> new WashSupplies(0, 0, 0));
    }

    @Test
    void testConstructorWithNegativeWater() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashSupplies(-1, 200, 300));
    }

    @Test
    void testConstructorWithNegativeShampoo() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashSupplies(100, -1, 300));
    }

    @Test
    void testConstructorWithNegativeWax() {
        assertThrows(IllegalArgumentException.class,
            () -> new WashSupplies(100, 200, -1));
    }
}
