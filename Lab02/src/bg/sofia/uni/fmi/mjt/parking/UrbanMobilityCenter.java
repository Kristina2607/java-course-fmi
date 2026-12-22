package bg.sofia.uni.fmi.mjt.parking;

import bg.sofia.uni.fmi.mjt.parking.location.Location; 
import bg.sofia.uni.fmi.mjt.parking.sanction.Sanction;
import bg.sofia.uni.fmi.mjt.parking.sanction.TowAway;
import bg.sofia.uni.fmi.mjt.parking.sanction.WheelClamp;
import bg.sofia.uni.fmi.mjt.parking.vehicle.LicensePlate;
import bg.sofia.uni.fmi.mjt.parking.vehicle.Vehicle;
import bg.sofia.uni.fmi.mjt.parking.zone.ParkingZone;
import bg.sofia.uni.fmi.mjt.parking.zone.BlueZone;
import bg.sofia.uni.fmi.mjt.parking.zone.GreenZone;

import java.time.LocalDateTime;
import java.util.Arrays;

public class UrbanMobilityCenter implements ParkingClientAPI, ParkingInspectorAPI {

    private BlueZone blueZone;
    private GreenZone greenZone;

    private ParkingPayment[] payments=new ParkingPayment[0];


    public UrbanMobilityCenter(BlueZone blueZone, GreenZone greenZone)
    {
       this.blueZone=blueZone;
       this.greenZone=greenZone;
    }

    @Override 
    public boolean sendSms(String smsNumber, String plate, LocalDateTime moment)
    {
        if(smsNumber==null || plate==null || moment==null)
        {
            return false;
        }
        else if(!smsNumber.equals(blueZone.getSmsNumber()) &&
            !smsNumber.equals(greenZone.getSmsNumber()))
        {
            return false;
        }

        LicensePlate lp = LicensePlate.parse(plate);
        if(lp==null)
        {
            return false;
        }
        
        ParkingZone zone = smsNumber.equals(blueZone.getSmsNumber())
        ? blueZone : greenZone;

        ParkingPayment payment=new ParkingPayment(lp, zone, moment);
        payments=Arrays.copyOf(payments, payments.length+1);
        payments[payments.length-1]=payment;

        return true;
    }

    /**
     * Inspects a parked vehicle at the given moment.
     *
     * @return a sanction if the location is in a zone and the parking there
     * is not paid at the given moment, or null if any argument is null,
     * the location is not in any zone, or the parking is paid
     */
    @Override 
    public Sanction inspect(Vehicle vehicle, Location location, LocalDateTime moment)
    {
        if(vehicle==null || location==null || moment==null)
        {
            return null;
        }
    
        ParkingZone zone;
        if(blueZone.contains(location))
        {
            zone=blueZone;
        }
        else if(greenZone.contains(location))
        {
            zone=greenZone;
        }
        else
        {
            return null;
        }

        for(int i=0;i<payments.length;i++)
        {
            LocalDateTime afterHour=payments[i].getMoment().plusHours(1);
            boolean sameTime = !moment.isBefore(payments[i].getMoment()) && moment.isBefore(afterHour);
            boolean sameLicensePlate = payments[i].getPlate().equals(vehicle.getLicensePlate());
            boolean sameZone = payments[i].getZone()==zone;
            
            if(sameTime && sameLicensePlate && sameZone)
            {
                return null;
            }
        }

        if(zone==blueZone)
        {
            return new TowAway(vehicle,zone);
        }
        else
        {
            return new WheelClamp(vehicle,zone);
        }
    }
}
