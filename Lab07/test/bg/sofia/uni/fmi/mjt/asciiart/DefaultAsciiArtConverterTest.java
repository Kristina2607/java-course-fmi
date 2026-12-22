package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;

import java.awt.image.BufferedImage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAsciiArtConverterTest  {
    private AsciiArtConverter converter;

    @BeforeEach
    void setUp() {
        converter = new DefaultAsciiArtConverter(
            new LuminanceBrightness(),
            new DensityRamp(),
            new PlainCellRenderer());
    }

    private BufferedImage createImage(int width, int height, int rgb) {
        BufferedImage image = new BufferedImage(
            width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, rgb);
            }
        }

        return image;
    }

    @Test 
    void testConstructorWithNullBrightnessConverter() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(null,
                new DensityRamp(), new PlainCellRenderer()));
    }

    @Test 
    void testConstructorWithNullRamp() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(new LuminanceBrightness(), 
                null, new PlainCellRenderer()));
    }

    @Test 
    void testConstructorWithNullRenderer() {
        assertThrows(IllegalArgumentException.class,
            () -> new DefaultAsciiArtConverter(new LuminanceBrightness(), 
                new DensityRamp(), null));
    }

    @Test 
    void testConvertWithNullImage() {
        assertThrows(IllegalArgumentException.class, 
            () -> converter.convert(null, 4));
    }

    @Test 
    void testConvertWithZeroOutputWidth() {
        BufferedImage image = createImage(4, 4, 0x000000);

        assertThrows(IllegalArgumentException.class, 
            () -> converter.convert(image, 0));
    }

    @Test 
    void testConvertWithNegativeOutputWidth() {
        BufferedImage image = createImage(4, 4, 0x000000);

        assertThrows(IllegalArgumentException.class, 
            () -> converter.convert(image, -1));
    }

    @Test 
    void testConvertWithOutputWidthGreaterThanImageWidth() {
        BufferedImage image = createImage(4, 4, 0x000000);

        assertThrows(IllegalArgumentException.class, 
            () -> converter.convert(image, 5));
    }

    @Test 
    void testConvertBlackImage() {
        BufferedImage image = createImage(4, 4, 0x000000);
        assertEquals("@@@@\n@@@@", converter.convert(image, 4));
    }

    @Test 
    void testConvertWhiteImage() {
        BufferedImage image = createImage(4, 4, 0xFFFFFF);
        assertEquals("    \n    ", converter.convert(image, 4));
    }

    @Test 
    void testConvertGreyImage() {
        BufferedImage image = createImage(4, 4, 0x808080);
        assertEquals("====\n====", converter.convert(image, 4));
    }

    @Test
    void testConvertWithReducedOutputWidth() {
        BufferedImage image = createImage(8, 8, 0x000000);
        assertEquals("@@@@\n@@@@", converter.convert(image, 4));
    }

    @Test
    void testConvertWithAverageCellColor() {
        BufferedImage image = createImage(1, 2, 0x000000);
        image.setRGB(0, 1, 0xFFFFFF);

        assertEquals("=", converter.convert(image, 1));
    }

    @Test
    void testConvertWithContrastStretch() {
        BufferedImage image = createImage(2, 2, 0x323232);

        image.setRGB(1, 0, 0xC8C8C8);
        image.setRGB(1, 1, 0xC8C8C8);

        assertEquals("@ ", converter.convert(image, 2));
    }

}
