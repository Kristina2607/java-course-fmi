package bg.sofia.uni.fmi.mjt.parking;

import java.time.LocalDateTime;

import bg.sofia.uni.fmi.mjt.parking.vehicle.LicensePlate;
import bg.sofia.uni.fmi.mjt.parking.zone.ParkingZone;


public class ParkingPayment 
{
    private LicensePlate plate;
    private ParkingZone zone;
    private LocalDateTime moment;

    public ParkingPayment(LicensePlate plate, ParkingZone zone, LocalDateTime moment)
    {
        this.plate=plate;
        this.zone=zone;
        this.moment=moment;
    }

    public LicensePlate getPlate() 
    {
        return plate;
    }

    public ParkingZone getZone() 
    {
        return zone;
    }

    public LocalDateTime getMoment() 
    {
        return moment;
    }
}
