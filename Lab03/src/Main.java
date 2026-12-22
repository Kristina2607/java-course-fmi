import bg.sofia.uni.fmi.mjt.tavern.TavernAPI;
import bg.sofia.uni.fmi.mjt.tavern.TavernAPIImpl;
//import bg.sofia.uni.fmi.mjt.tavern.event.Cheat;
//import bg.sofia.uni.fmi.mjt.tavern.event.Drink;
import bg.sofia.uni.fmi.mjt.tavern.event.Insult;
//import bg.sofia.uni.fmi.mjt.tavern.event.Leave;
//import bg.sofia.uni.fmi.mjt.tavern.event.Pay;
//import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Cheater;
import bg.sofia.uni.fmi.mjt.tavern.guest.Drunkard;
//import bg.sofia.uni.fmi.mjt.tavern.guest.Peacemaker;
//import bg.sofia.uni.fmi.mjt.tavern.guest.Hothead;

public class Main {
    public static void main(String[] args) {
        TavernAPI tavern = new TavernAPIImpl(2);

tavern.admit(new Drunkard("Митко"));
tavern.admit(new Cheater("Гошо"));

tavern.handle(new Insult("Гошо", "Митко"));

System.out.println(tavern.moodOf("Митко")); // TENSE
    }
}
