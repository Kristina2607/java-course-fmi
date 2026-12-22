package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Peacemaker extends Guest {

    public Peacemaker(String name){
        super(name);
    }

    @Override
    public Mood reactToInsult(){
        return mood;
    }

    @Override 
    public Mood reactToCheat(){
        return mood;
    }

    @Override
    public int getDrunkLimit(){
        return 5;
    }

    @Override 
    public void intervene(Guest victim){
       victim.setMood(victim.getMood().calmDown());
    }
}
