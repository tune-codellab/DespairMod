package com.despairmod.client;

public final class ClientEnhancementData
{
    private static int countA = 0;
    private static int countB = 0;
    private static int countC = 0;
    private static int countD = 0;

    private ClientEnhancementData()
    {
    }

    public static int getCountA()
    {
        return countA;
    }

    public static int getCountB()
    {
        return countB;
    }

    public static int getCountC()
    {
        return countC;
    }

    public static int getCountD()
    {
        return countD;
    }

    public static void setCounts(int a, int b, int c, int d)
    {
        countA = a;
        countB = b;
        countC = c;
        countD = d;
    }
}
