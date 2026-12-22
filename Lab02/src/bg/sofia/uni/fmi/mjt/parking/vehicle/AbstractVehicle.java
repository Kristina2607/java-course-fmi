package bg.sofia.uni.fmi.mjt.parking.vehicle;

public abstract class AbstractVehicle implements Vehicle {

    private LicensePlate licensePlate;
    public AbstractVehicle(LicensePlate licensePlate)
    {
        this.licensePlate=licensePlate;
    }

    @Override 
    public LicensePlate getLicensePlate()
    {
        return licensePlate;
    }
    
    @Override
    public abstract int getSurcharge();
}
