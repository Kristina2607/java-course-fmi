package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Drunkard extends Guest {
    public Drunkard(String name){
        super(name);
    }

    @Override 
    public Mood reactToInsult(){
        return mood=mood.escalate();
    }

    @Override 
    public Mood reactToCheat(){
        return mood;
    }

    @Override
    public int getDrunkLimit(){
        return 2;
    }

    @Override 
    public void intervene(Guest victim){
        return;
    }
}
