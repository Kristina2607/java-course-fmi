package bg.sofia.uni.fmi.mjt.parking.zone;

import bg.sofia.uni.fmi.mjt.parking.location.Location;

public class BlueZone extends AbstractZone
{
    double radius;
    public BlueZone(String name, Location center, double radius)
    {
        super(name, center, "1302");
        this.radius=radius;
    }

    @Override
    public boolean contains(Location location)
    {
         if(location==null)
        {
            return false;
        }

        return getDistance(location) <= radius;
    }
}
