package bg.sofia.uni.fmi.mjt.parking.zone;

import bg.sofia.uni.fmi.mjt.parking.location.Location;

public abstract class AbstractZone implements ParkingZone
{
    private String name;
    private String SMS;
    private Location center;

    AbstractZone(String name, Location center, String SMS)
    {
        this.name=name;
        this.SMS=SMS;
        this.center=center;
    }

    @Override
    public String getName()
    {
        return this.name;
    }

    @Override
    public String getSmsNumber()
    {
        return this.SMS;
    }

    @Override
    public abstract boolean contains(Location location);

    protected double getDistance(Location location) 
    {
        return center.getDistance(location);
    }
}
