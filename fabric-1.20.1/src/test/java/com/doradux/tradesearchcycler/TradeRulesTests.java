package com.doradux.tradesearchcycler;

/** Does not initialize or launch Minecraft. */
public final class TradeRulesTests {
    public static void main(String[] args) {
        int checks = 0;
        for (int level = 0; level <= 5; level++) {
            for (int merchant = 0; merchant <= 5; merchant++) {
                for (int xp : new int[]{0, 1, 10, 100}) {
                    boolean expected = level == 1 && merchant <= 1 && xp == 0;
                    if (TradeRules.canCycle(level, merchant, xp) != expected)
                        throw new AssertionError("Wrong level/xp eligibility");
                    checks++;
                }
            }
        }
        for (int a = 0; a <= 5; a++) for (int b = 0; b <= 5; b++) {
            int best = TradeRules.prefer(a,b) ? b : a;
            int expected = a == 0 ? b : b == 0 ? a : Math.min(a,b);
            if (best != expected) throw new AssertionError("Known earliest level must win");
            checks++;
        }
        System.out.println("PASS: " + checks + " trade level and catalogue merge checks");
    }
}
