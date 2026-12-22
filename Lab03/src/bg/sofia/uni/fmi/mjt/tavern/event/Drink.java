package bg.sofia.uni.fmi.mjt.tavern.event;

/**
 * A guest orders rakias.
 *
 * @throws IllegalArgumentException if the guest is null or blank
 * @throws IllegalArgumentException if the rakias are not positive
 */
public record Drink(String guest, int rakias) implements Event {

    public Drink(String guest, int rakias)
    {
        if(guest==null || guest.isBlank()){
            throw new IllegalArgumentException("No guest");
        }
        if(rakias<=0){
            throw new IllegalArgumentException("Unpositive value");
        }
        this.guest=guest;
        this.rakias=rakias;
    }
}
