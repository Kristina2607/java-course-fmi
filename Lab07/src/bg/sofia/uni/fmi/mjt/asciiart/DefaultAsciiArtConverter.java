package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;

import java.awt.image.BufferedImage;

public class DefaultAsciiArtConverter implements AsciiArtConverter {

    private static final int ASPECT_CORRECTION = 2;
    private static final int MAX_BRIGHTNESS = 255;

    private final BrightnessConverter brightnessConverter;
    private final CharacterRamp ramp;
    private final CellRenderer renderer;

    public DefaultAsciiArtConverter(BrightnessConverter brightnessConverter, 
                                    CharacterRamp ramp, 
                                    CellRenderer renderer) {
        if (brightnessConverter == null || ramp == null || renderer == null) {
            throw new IllegalArgumentException("The object cannot be null");
        }
        
        this.brightnessConverter = brightnessConverter;
        this.ramp = ramp;
        this.renderer = renderer;
    }

    private int calculateAvgColor(BufferedImage image,
                                int startX, int startY,
                                int cellWidth, int cellHeight) {
        long redSum = 0;
        long greenSum = 0;
        long blueSum = 0;
        for (int y = startY; y < startY + cellHeight; y++) {
            for (int x = startX; x < startX + cellWidth; x++) {
                int rgb = image.getRGB(x, y);

                redSum += RgbUtils.getRed(rgb);
                greenSum += RgbUtils.getGreen(rgb);
                blueSum += RgbUtils.getBlue(rgb);
            }
        }

        long pixelCount = (long) cellWidth * cellHeight;

        int red = (int) (redSum / pixelCount);
        int green = (int) (greenSum / pixelCount);
        int blue = (int) (blueSum / pixelCount);

        return RgbUtils.packRgb(red, green, blue);
    }

    private int stretchContrast(int brightness, int min, int max) {
        if (min == max) {
            return brightness;
        }

        return (brightness - min) * MAX_BRIGHTNESS / (max - min);
    }

    private String renderCells(int[][] avgColors, int[][] brightnessValues, int min, int max) {
        StringBuilder output = new StringBuilder();

        int rows = avgColors.length;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < avgColors[row].length; col++) {
                int brightness = brightnessValues[row][col];
                int rgb = avgColors[row][col];

                int stretched = stretchContrast(brightness, min, max);
                char symbol = ramp.charFor(stretched);

                renderer.appendCell(output, symbol, rgb);
            }
            renderer.endRow(output);

            if (row < rows - 1) {
                output.append('\n');
            }
        }
        return output.toString();
    }

    private void validateInput(BufferedImage image, int outputWidth) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }

        if (outputWidth <= 0 || outputWidth > image.getWidth()) {
            throw new IllegalArgumentException("Invalid output width");
        }
    }

    @Override
    public String convert(BufferedImage image, int outputWidth) {
        validateInput(image, outputWidth);

        int cellWidth = image.getWidth() / outputWidth;
        int cellHeight = cellWidth * ASPECT_CORRECTION;
        int cols = image.getWidth() / cellWidth;
        int rows = image.getHeight() / cellHeight;

        int min = MAX_BRIGHTNESS;
        int max = 0;

        int[][] avgColors = new int[rows][cols];
        int[][] brightnessValues = new int[rows][cols];

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int rgb = calculateAvgColor(image, col * cellWidth, row * cellHeight,
                        cellWidth, cellHeight);
                int brightness = brightnessConverter.brightness(rgb);

                avgColors[row][col] = rgb;
                brightnessValues[row][col] = brightness;

                min = Math.min(min, brightness);
                max = Math.max(max, brightness);
            }
        }

        return renderCells(avgColors, brightnessValues, min, max);
    }
}
