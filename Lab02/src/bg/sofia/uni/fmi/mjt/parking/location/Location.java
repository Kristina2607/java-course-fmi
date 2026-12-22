package bg.sofia.uni.fmi.mjt.parking.location;

public class Location {
    private double x;
    private double y;

    public Location(double x, double y)
    {
        this.x=x;
        this.y=y;
    }

    public double getX()
    {
        return this.x;
    }

    public double getY()
    {
        return this.y;
    }

    public double getDistance(Location center)
    {
        double dx = center.getX() - this.getX();
        double dy = center.getY() - this.getY();

        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance;
    }
    
}
