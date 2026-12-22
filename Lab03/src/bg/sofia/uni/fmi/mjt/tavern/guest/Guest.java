package bg.sofia.uni.fmi.mjt.tavern.guest;

public abstract class Guest {
    private final String name;
    protected Mood mood=Mood.CALM;
    protected int bill=0;
    protected int numberOfRakia=0;

    public Guest(String name){
        if(name==null || name.isBlank()){
            throw new IllegalArgumentException("No name");
        }
        this.name=name;
    }

    public String getName(){
        return this.name;
    }

    public Mood getMood(){
        return this.mood;
    }

    public int getNumberOfRakia(){
        return this.numberOfRakia;
    }

    public int getBill(){
        return this.bill;
    }

    public void setMood(Mood mood)
    {
        this.mood=mood;
    }

    public void payBill(int amount){
        this.bill-=amount;
        if(this.bill<0){
            this.bill=0;
        }
    }

    public void addToBill(int price){
        this.bill+=price;
    }

    public void addRakia(int amount){
        this.numberOfRakia+=amount;
    }

    public boolean isDrunk(){
        return numberOfRakia>=this.getDrunkLimit();
    }

    public void reset(){
        this.numberOfRakia=0;
        this.bill=0;
        this.mood=Mood.CALM;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Guest other = (Guest) obj;
        if (name == null) {
            if (other.name != null)
                return false;
        } else if (!name.equals(other.name))
            return false;
        return true;
    }

    public abstract Mood reactToInsult();
    public abstract Mood reactToCheat();
    public abstract int getDrunkLimit();
    public abstract void intervene(Guest victim);
}
