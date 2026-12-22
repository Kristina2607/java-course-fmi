package bg.sofia.uni.fmi.mjt.tavern.event;

/**
 * A guest pays a part of the tab.
 *
 * @throws IllegalArgumentException if the guest is null or blank
 * @throws IllegalArgumentException if the amount is not positive
 */
public record Pay(String guest, int amount) implements Event{

    public Pay(String guest, int amount){
        if(guest==null || guest.isBlank()){
            throw new IllegalArgumentException("No guest");
        }
        else if(amount<=0){
            throw new IllegalArgumentException("Unpositive amount");
        }

        this.guest=guest;
        this.amount=amount;
    }
}
