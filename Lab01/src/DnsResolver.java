public class DnsResolver
{
    public static String findNext(String[] from, String[] to, String start)
    {
        for(int i=0;i<from.length;i++)
        {
            if(from[i].equals(start))
            {
                return to[i];
            }
        }
        return null;
    }

    public static String resolve(String[] from, String[] to, String start)
    {
        String slow=start;
        String fast=start;

        while(true)
        {
            String next=findNext(from, to, slow);
            if(next==null)
            {
                return slow;
            }

            slow=next;

            if(fast!=null)
            {
                fast=findNext(from, to, fast);
                if(fast!=null)
                {
                   fast=findNext(from, to, fast);
                }
                if(fast!=null && slow.equals(fast))
                {
                    return null;
                }
            }
        }
    }
}