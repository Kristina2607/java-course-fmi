package bg.sofia.uni.fmi.mjt.tavern.event;

/**
 * A guest leaves the tavern.
 *
 * @throws IllegalArgumentException if the guest is null or blank
 */
public record Leave(String guest) implements Event {
    
    public Leave(String guest){
        if(guest==null || guest.isBlank()){
            throw new IllegalArgumentException("No guest");
        }

        this.guest=guest;
    }
}
