package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Cotton;

public class CottonProgram implements WashProgram<Cotton> {
    
    private static final int TEMP_COTTON = 90;
    public CottonProgram() { 
        super();
    }

    @Override
    public int getTemperature() {
        return TEMP_COTTON;
    }

    @Override 
    public void wash(Cotton cGarment) {
        if (cGarment == null) {
            throw new IllegalArgumentException("Invalid cotton garment");
        }
        cGarment.markClean();
    }
}
