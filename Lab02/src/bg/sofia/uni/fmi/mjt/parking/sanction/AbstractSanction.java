package bg.sofia.uni.fmi.mjt.parking.sanction;

import bg.sofia.uni.fmi.mjt.parking.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.parking.zone.ParkingZone;

public abstract class AbstractSanction implements Sanction 
{
    private Vehicle vehicle;
    private ParkingZone zone;

    AbstractSanction(Vehicle vehicle, ParkingZone zone) 
    {
        this.vehicle=vehicle;
        this.zone=zone;
    }

    @Override
    public Vehicle getVehicle()
    {
        return this.vehicle;
    }

    @Override
    public ParkingZone getZone()
    {
        return this.zone;
    }

    @Override 
    public abstract int getAmount();
        
}

