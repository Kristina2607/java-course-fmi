package bg.sofia.uni.fmi.mjt.tavern.event;

public record Cheat(String cheater, String victim) implements Event {

    public Cheat(String cheater, String victim){
        if(cheater==null || victim==null || cheater.isBlank() || victim.isBlank()){
            throw new IllegalArgumentException("No guest");
        }
        if(cheater.equals(victim)){
            throw new IllegalArgumentException("Unappropriate input");
        }

        this.cheater=cheater;
        this.victim=victim;
    }
}
