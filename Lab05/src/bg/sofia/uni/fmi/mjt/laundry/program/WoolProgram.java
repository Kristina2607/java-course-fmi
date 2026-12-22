package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Wool;

public class WoolProgram implements WashProgram<Wool> {
    
    private static final int TEMP_WOOL = 40;
    public WoolProgram() { 
        super();
    }

    @Override 
    public int getTemperature() {
        return TEMP_WOOL;
    }

    @Override
    public void wash(Wool wGarment) {
        if (wGarment == null) {
            throw new IllegalArgumentException("Invalid wool garment");
        }

        wGarment.markClean();
    }
}
