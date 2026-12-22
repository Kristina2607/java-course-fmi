package bg.sofia.uni.fmi.mjt.parking.sanction;

import bg.sofia.uni.fmi.mjt.parking.zone.ParkingZone;
import bg.sofia.uni.fmi.mjt.parking.vehicle.Vehicle;

public class WheelClamp extends AbstractSanction
{
    public WheelClamp(Vehicle vehicle, ParkingZone zone)
    {
        super(vehicle, zone);
    }

    @Override 
    public int getAmount()
    {
        return 15 + this.getVehicle().getSurcharge();
    }
}
