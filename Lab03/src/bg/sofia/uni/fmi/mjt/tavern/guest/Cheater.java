package bg.sofia.uni.fmi.mjt.tavern.guest;

public class Cheater extends Guest {

    public Cheater(String name){
        super(name);
    }

    @Override
    public Mood reactToInsult(){
        return mood=mood.escalate();
    }

    @Override
    public Mood reactToCheat(){
        return mood=mood.calmDown();
    }

    @Override
    public int getDrunkLimit(){
        return 3;
    }

    @Override 
    public void intervene(Guest victim){
        return;
    }
}
