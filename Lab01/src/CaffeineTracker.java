public class CaffeineTracker {

    public static double caffeineAtTime(int[] intakeTimes, int[] mg, int now)
    {
        double quantity=0.0;
        for(int i=0; i<intakeTimes.length; i++)
        {
            if(now>=intakeTimes[i])
            {
                quantity+=mg[i] * Math.pow(0.5, (now - intakeTimes[i]) / 300.0);
            }
        }
        return quantity;
    }

    public static void main(String[] args)
    {
        check("case1 (expect ~100.0)", caffeineAtTime(new int[] {0}, new int[] {200}, 300), 100.0);
        check("case2 (expect ~141.42)", caffeineAtTime(new int[] {0}, new int[] {200}, 150), 141.42);
        check("case3 (expect 95.0)", caffeineAtTime(new int[] {100}, new int[] {95}, 100), 95.0);
    }

    static void check(String label, double actual, double expected)
    {
        boolean ok=Math.abs(actual - expected)<0.5;
        System.out.printf("%-24s actual=%-10.4f %s%n",
            label, actual, ok ? "PASS" : "FAIL  (expected ~" + expected + ")");
    }
}
