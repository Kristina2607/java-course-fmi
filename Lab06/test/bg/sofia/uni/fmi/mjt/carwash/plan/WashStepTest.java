package bg.sofia.uni.fmi.mjt.carwash.plan;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WashStepTest {
    private static final int PREWASH_WATER = 10;
    private static final int SHAMPOO_WATER = 5;
    private static final int SHAMPOO_AMOUNT = 20;
    private static final int RINSE_WATER = 15;
    private static final int WAX_AMOUNT = 10;

    @Test
    void testPrewashConsumption() {
        assertEquals(PREWASH_WATER, WashStep.PREWASH.getWaterLitres());
        assertEquals(0, WashStep.PREWASH.getShampooMl());
        assertEquals(0, WashStep.PREWASH.getWaxMl());
    }

    @Test
    void testShampooConsumption() {
        assertEquals(SHAMPOO_WATER, WashStep.SHAMPOO.getWaterLitres());
        assertEquals(SHAMPOO_AMOUNT, WashStep.SHAMPOO.getShampooMl());
        assertEquals(0, WashStep.SHAMPOO.getWaxMl());
    }

    @Test
    void testRinseConsumption() {
        assertEquals(RINSE_WATER, WashStep.RINSE.getWaterLitres());
        assertEquals(0, WashStep.RINSE.getShampooMl());
        assertEquals(0, WashStep.RINSE.getWaxMl());
    }

    @Test
    void testWaxConsumption() {
        assertEquals(0, WashStep.WAX.getWaterLitres());
        assertEquals(0, WashStep.WAX.getShampooMl());
        assertEquals(WAX_AMOUNT, WashStep.WAX.getWaxMl());
    }

    @Test
    void testDryConsumption() {
        assertEquals(0, WashStep.DRY.getWaterLitres());
        assertEquals(0, WashStep.DRY.getShampooMl());
        assertEquals(0, WashStep.DRY.getWaxMl());
    }
}
