package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LuminanceBrightnessTest {
    private static final int WHITE_MASK = 0xFFFFFF;
    private static final int GREEN_MASK = 0x00FF00;
    
    private static final int WHITE_BRIGHNESS = 255;
    private static final int GREEN_BRIGHNESS = 150;

    private BrightnessConverter converter;

    @BeforeEach
    void setUp() {
        converter = new LuminanceBrightness();
    }

    @Test
    void testBrightnessOfBlackPixel() {
        int rgb = 0x000000;

        assertEquals(0, converter.brightness(rgb), 
            "Black pixel shoul have brightness 0");
    }

    @Test
    void testBrightnessOfWhitePixel() {
        int rgb = WHITE_MASK;

        assertEquals(WHITE_BRIGHNESS, converter.brightness(rgb), 
            "White pixel shoul have brightness 255");
    }

    @Test
    void testBrightnessOfGreenPixel() {
        int rgb = GREEN_MASK;

        assertEquals(GREEN_BRIGHNESS, converter.brightness(rgb), 
            "Green pixel shoul have brightness 150");
    }
}
