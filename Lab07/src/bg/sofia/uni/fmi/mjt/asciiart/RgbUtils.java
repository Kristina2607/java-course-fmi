package bg.sofia.uni.fmi.mjt.asciiart;

public class RgbUtils {
    private static final int COLOR_MASK = 0xFF;
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;

    public static int getRed(int rgb) {
        return ((rgb >> RED_SHIFT) & COLOR_MASK);
    }

    public static int getGreen(int rgb) {
        return ((rgb >> GREEN_SHIFT) & COLOR_MASK);
    }

    public static int getBlue(int rgb) {
        return rgb & COLOR_MASK;
    }

    public static int packRgb(int red, int green, int blue) {
        return (red << RED_SHIFT) | (green << GREEN_SHIFT) | blue;
    }

}
