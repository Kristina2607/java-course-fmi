package bg.sofia.uni.fmi.mjt.parking.zone;

import bg.sofia.uni.fmi.mjt.parking.location.Location;

public class GreenZone extends AbstractZone
{
    double innerRadius;
    double outerRadius;

    public GreenZone(String name, Location center, double innerRadius, double outerRadius)
    {
        super(name, center, "1303");
        this.innerRadius=innerRadius;
        this.outerRadius=outerRadius;
    }

    @Override 
    public boolean contains(Location location)
    {
        if(location==null)
        {
            return false;
        }
        double distance=getDistance(location);

        return this.innerRadius < distance && distance <= this.outerRadius;
    }
}
