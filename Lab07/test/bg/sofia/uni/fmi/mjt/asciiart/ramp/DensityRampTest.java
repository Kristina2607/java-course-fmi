package bg.sofia.uni.fmi.mjt.asciiart.ramp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DensityRampTest {
    private CharacterRamp ramp;
    private CharacterRamp invertedRamp;

    @BeforeEach
    void setUp() {
        ramp = new DensityRamp();
        invertedRamp = new DensityRamp(true);
    }
    
    @Test
    void testCharForWithNegativeBrightness() {
        assertThrows(IllegalArgumentException.class,
            () -> ramp.charFor(-1));
    }

    @Test
    void testCharForWithGreaterThanMaxBrightness() {
        assertThrows(IllegalArgumentException.class,
            () -> ramp.charFor(256));
    }

    @Test
    void testCharForMinimumBrightness() {
        assertEquals('@', ramp.charFor(0),
            "Minimum brightness should map to the darkest character");
    }

    @Test
    void testCharForMaximumBrightness() {
        assertEquals(' ', ramp.charFor(255),
            "Maximum brightness should map to the brightest character");
    }

    @Test
    void testCharForMinimumBrightnessInverted() {
        assertEquals(' ', invertedRamp.charFor(0),
            "Minimum brightness should map to the brightest character when inverted");
    }

    @Test
    void testCharForMaximumBrightnessInverted() {
        assertEquals('@', invertedRamp.charFor(255),
            "Maximum brightness should map to the darkest character when inverted");
    }

    @Test
    void testCharForRandomBrightness() {
        assertEquals('+', ramp.charFor(100),
            "This brightness should map to '+'");
    }

    @Test
    void testCharForRandomBrightnessInverted() {
        assertEquals('.', invertedRamp.charFor(50),
            "This brightness should map to '.' when inverted");
    }
}
