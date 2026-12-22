package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Hothead extends Guest{
    public Hothead(String name){
        super(name);
    }    

    @Override
    public Mood reactToInsult(){
        return mood=Mood.BRAWLING;
    }

    @Override
    public Mood reactToCheat(){
        mood=mood.escalate();
        return mood=mood.escalate();
    }

    @Override
    public int getDrunkLimit(){
        return 4;
    }

    @Override 
    public void intervene(Guest victim){
        victim.setMood(victim.getMood().escalate());
    }
}
