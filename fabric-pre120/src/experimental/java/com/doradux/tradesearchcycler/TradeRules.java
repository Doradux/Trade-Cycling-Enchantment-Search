package com.doradux.tradesearchcycler;

/** Unknown or advanced tiers are never eligible for automatic cycling. */
final class TradeRules {
    private TradeRules() {}
    static boolean selectable(int level) { return level == 1; }
    static boolean canCycle(int level, int merchantLevel, int xp) {
        return selectable(level) && merchantLevel <= 1 && xp == 0;
    }
    static boolean prefer(int oldLevel, int newLevel) {
        return oldLevel == 0 || (newLevel != 0 && newLevel < oldLevel);
    }
}
