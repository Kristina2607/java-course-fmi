package bg.sofia.uni.fmi.mjt.asciiart.ramp;

public class DensityRamp implements CharacterRamp {

    private static final String RAMP = " .:-=+*#%@";
    private static final int MAX_BRIGHTNESS = 255;

    private final boolean inverted;
    public DensityRamp() {
        this(false);
    }

    public DensityRamp(boolean inverted) {
        this.inverted = inverted;
    }
    
    public char charFor(int brightness) {
        if (brightness < 0 || brightness > MAX_BRIGHTNESS) {
            throw new IllegalArgumentException("Brightness should be between 0 and 255");
        }

        double index;
        if (inverted) {
            index = brightness / (double)MAX_BRIGHTNESS * (RAMP.length() - 1);
        } else {
            index = ((double)MAX_BRIGHTNESS - brightness) / (double)MAX_BRIGHTNESS * (RAMP.length() - 1);
        }

        return RAMP.charAt((int) index);
    }
}
