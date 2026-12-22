package bg.sofia.uni.fmi.mjt.parking.vehicle;

public class LicensePlate 
{
    private String text;
    private LicensePlate(String text)
    {
       this.text=text;
    }

    @Override
    public boolean equals(Object obj) 
    {
        if (this == obj) 
        {
            return true;
        }

        if (!(obj instanceof LicensePlate)) 
        {
            return false;
        }

        LicensePlate other = (LicensePlate) obj;
        return this.text.equals(other.text);
    }

    @Override
    public int hashCode() 
    {
        return text.hashCode();
    }

    public String toString()
    {
        return text;
    }

    public static LicensePlate parse(String text)
    {
        if(text==null || text.length()==0)
        {
            return null;
        }

        text=text.replace("-","").replace(" ", "").toUpperCase();

        String cyrillic = "АВЕКМНОРСТУХ";
        String latin = "ABEKMHOPCTYX";
        String result="";

        for(int i=0;i<text.length();i++)
        {
            char ch=text.charAt(i);
            int index=cyrillic.indexOf(ch);

            if(index!=-1)
            {
                ch=latin.charAt(index);
            }
            result+=ch;
        }

        if(result.length()<6 || result.length()>8)
        {
            return null;
        }

        int digitStart = Character.isDigit(result.charAt(1)) ? 1 : 2;
        int lettersAfter=result.length()-digitStart-4;

        if(lettersAfter<1 || lettersAfter>2)
        {
            return null;
        }

        for(int i=0;i<result.length();i++)
        {
            char ch=result.charAt(i);
            if(i>=digitStart && i<digitStart+4)
            {
                if(ch<'0' || ch>'9')
                {
                    return null;
                }
            }
            else
            {
                if(latin.indexOf(ch)==-1)
                {
                    return null;
                }
            }
        }

        return new LicensePlate(result);
    }
}
