package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import bg.sofia.uni.fmi.mjt.asciiart.RgbUtils;

public class LuminanceBrightness implements BrightnessConverter {
    
    private static final double RED_WEIGHT = 0.299;
    private static final double GREEN_WEIGHT = 0.587;
    private static final double BLUE_WEIGHT = 0.114;
    private static final int MAX_BRIGHTNESS = 255;
    
    public LuminanceBrightness() {
    }
    
    @Override
    public int brightness(int rgb) {
        int red = RgbUtils.getRed(rgb);
        int green = RgbUtils.getGreen(rgb);
        int blue = RgbUtils.getBlue(rgb);
        
        double result = RED_WEIGHT * red + GREEN_WEIGHT * green + BLUE_WEIGHT * blue;
        int roundedRes = (int) Math.round(result);
        return Math.max(0, Math.min(MAX_BRIGHTNESS, roundedRes));
    }
}
