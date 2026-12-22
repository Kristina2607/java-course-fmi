package bg.sofia.uni.fmi.mjt.tavern;

import java.util.Arrays;

import bg.sofia.uni.fmi.mjt.tavern.event.Event;
import bg.sofia.uni.fmi.mjt.tavern.event.Drink;
import bg.sofia.uni.fmi.mjt.tavern.event.Cheat;
import bg.sofia.uni.fmi.mjt.tavern.event.Insult;
import bg.sofia.uni.fmi.mjt.tavern.event.Pay;
import bg.sofia.uni.fmi.mjt.tavern.event.Leave;

import bg.sofia.uni.fmi.mjt.tavern.exception.BannedGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.BrawlException;
import bg.sofia.uni.fmi.mjt.tavern.exception.CheatingException;
import bg.sofia.uni.fmi.mjt.tavern.exception.GuestAlreadyInsideException;
import bg.sofia.uni.fmi.mjt.tavern.exception.InsultException;
import bg.sofia.uni.fmi.mjt.tavern.exception.NoSuchGuestException;
import bg.sofia.uni.fmi.mjt.tavern.exception.ProvocationException;
import bg.sofia.uni.fmi.mjt.tavern.exception.UnpaidTabException;
import bg.sofia.uni.fmi.mjt.tavern.guest.Guest;
import bg.sofia.uni.fmi.mjt.tavern.guest.Mood;

public class TavernAPIImpl implements TavernAPI{
    private final int rakiaPrice;
    private Guest [] guests;
    private String[] bannedGuests;

    public TavernAPIImpl(int rakiaPrice){
        if(rakiaPrice<=0){
            throw new IllegalArgumentException("The price can't be inpositive");
        }

        this.rakiaPrice=rakiaPrice;
        this.guests = new Guest[0];
        this.bannedGuests = new String[0];
    }

    private Guest findGuest(String name){
        if(name==null || name.isBlank()){
            throw new IllegalArgumentException("Invalid name");
        }

        for(Guest guest : guests){
            if(guest.getName().equals(name)){
                return guest;
            }
        }

        throw new NoSuchGuestException("This guest is not inside");
    }

    private boolean isGuestInside(String name){
        for(Guest guest: guests){
            if(guest.getName().equals(name)){
                return true;
            }
        }
        return false;
    }

    private void removeGuest(Guest guest){
        int indexToRemove=-1;
        for(int i=0; i<guests.length;i++){
            if(guests[i].equals(guest)){
                indexToRemove=i;
                break;
            }
        }

        if(indexToRemove==-1){
            throw new NoSuchGuestException("This guest is not inside");
        }

        Guest[] newGuests=Arrays.copyOf(guests, guests.length -1);
        for(int i=indexToRemove; i<newGuests.length; i++){
            newGuests[i]=guests[i+1];
        }
        guests=newGuests;
    }

    @Override 
    public void admit(Guest guest){
        if(guest==null){
            throw new IllegalArgumentException("No guest");
        }
        
        for(int i=0;i<bannedGuests.length;i++){
            if(bannedGuests[i].equals(guest.getName())){
                throw new BannedGuestException("This guest is already banned");
            }
        }
        
        if(isGuestInside(guest.getName())){
            throw new GuestAlreadyInsideException("This guest is already inside");
        }

        guest.reset();
        guests=Arrays.copyOf(guests, guests.length+1);
        guests[guests.length - 1]=guest;
    }

    @Override 
    public void handle(Event event)
    {
        if(event==null){
            throw new IllegalArgumentException("No event");
        }

       switch (event){
            case Drink drink -> handleDrink(drink);
            case Cheat cheat -> handleCheat(cheat);
            case Insult insult -> handleInsult(insult);
            case Leave leave -> handleLeave(leave);
            case Pay pay -> handlePay(pay);
       }
    }

    private void handleDrink(Drink drink){
        Guest guest=findGuest(drink.guest());
        
        guest.addRakia(drink.rakias());
        guest.addToBill(drink.rakias()*rakiaPrice);
    }

    private void handleProvocation(Event event){
        String offenderName;
        String victimName;

        switch(event){
            case Insult insult -> {
                offenderName=insult.from();
                victimName=insult.to();
            }
            case Cheat cheat -> {
                offenderName=cheat.cheater();
                victimName=cheat.victim();
            }
            default -> throw new IllegalArgumentException("Invalid provocation event");
        }

        Guest offender=findGuest(offenderName);
        Guest victim=findGuest(victimName);

        Mood previousMood=victim.getMood();
        switch(event){
            case Insult _ -> victim.reactToInsult();
            case Cheat _ -> victim.reactToCheat();
            default -> throw new IllegalArgumentException("Invalid provocation event");
        }

        if(victim.isDrunk() && victim.getMood().ordinal() > previousMood.ordinal()){
            victim.setMood(victim.getMood().escalate());
        }

        for(Guest guest: guests)
        {
            if(guest.equals(offender) || guest.equals(victim)){
                continue;
            }
            guest.intervene(victim);
        }

        if(victim.getMood() == Mood.BRAWLING)
        {
            removeGuest(offender);
            removeGuest(victim);

            banGuest(offenderName);
            banGuest(victimName);

            try{
                switch(event){
                    case Insult _ -> throw new InsultException("Insult!");
                    case Cheat _ -> throw new CheatingException("Cheat!");
                    default -> throw new IllegalArgumentException("Invalid provocation");
                }
            }
            catch(ProvocationException e){
                throw new BrawlException("A brawl has started.", e);
            }
        }
    }

    private void handleCheat(Cheat cheat){
        handleProvocation(cheat);
    }

    private void handleInsult(Insult insult){
        handleProvocation(insult);
    }

    private void handleLeave(Leave leave){
        Guest guest=findGuest(leave.guest());

        removeGuest(guest);
        if(guest.getBill()>0){
            banGuest(guest.getName());
            throw new UnpaidTabException("Unpaid bill");
        }
    }

    private void handlePay(Pay pay){
        Guest guest=findGuest(pay.guest());
        guest.payBill(pay.amount());
    }

    @Override 
    public Mood moodOf(String name){
       return findGuest(name).getMood();
    }

    public int tabOf(String name){
        return findGuest(name).getBill();
    }

    public String[] guestsInside(){
        String[] guestsNames=new String[guests.length];
        for(int i=0;i<guests.length;i++){
            guestsNames[i]=guests[i].getName();
        }
        return guestsNames;
    }

    private void banGuest(String name){
        bannedGuests=Arrays.copyOf(bannedGuests, bannedGuests.length + 1);
        bannedGuests[bannedGuests.length -1]=name;
    }

    public String[] bannedGuests(){
        return Arrays.copyOf(bannedGuests, bannedGuests.length);
    }

}
