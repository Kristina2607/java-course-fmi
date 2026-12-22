package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

public class GentleProgram implements WashProgram<Garment> {

    private static final int TEMP_GENTLE = 30;
    public GentleProgram() { 
        super();
    }

    @Override
    public int getTemperature() {
        return TEMP_GENTLE;
    }

    @Override
    public void wash(Garment garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Invalid garment");
        }

        garment.markClean();
    }
}
