package bg.sofia.uni.fmi.mjt.tavern.event;

/**
 * One guest insults another.
 *
 * @throws IllegalArgumentException if any of the names is null or blank
 * @throws IllegalArgumentException if from and to are the same name (names are compared exactly, case-sensitive)
 */
public record Insult(String from, String to) implements Event
{
    public Insult(String from, String to){
        if(from==null || to==null || from.isBlank() || to.isBlank()){
            throw new IllegalArgumentException("No guest");
        }
        if(from.equals(to)){
            throw new IllegalArgumentException("Unappropriate input");
        }
        
        this.from=from;
        this.to=to;
    }
}
