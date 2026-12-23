package com.epicness.fundamentals.logic.fallingblocks;

/** Outgoing attack before any opponent-specific blocking or cancellation. */
public final class FallingBlocksScore {
    public enum Spin { NONE, MINI, FULL }

    private final FallingBlocksRules<?> rules;
    private int lines, combo, backToBack;
    private long attack;

    FallingBlocksScore(FallingBlocksRules<?> rules) { this.rules = rules; }

    void place(int cleared, Spin spin, boolean allClear, long tick) {
        if (cleared == 0) {
            combo = 0;
            return;
        }
        lines += cleared;
        int[] table = spin == Spin.FULL ? rules.spinAttack : spin == Spin.MINI ? rules.miniAttack : rules.clearAttack;
        int last = table.length - 1;
        double base = table[Math.min(cleared, last)] + (double) Math.max(0, cleared - last) * rules.extraLineAttack;
        boolean difficult = cleared >= rules.difficultClearRows || spin != Spin.NONE || allClear;
        int surge = 0;
        if (difficult) {
            if (backToBack > 0) base += rules.backToBackBonus;
            backToBack++;
        } else {
            if (backToBack > rules.surgeThreshold) surge = backToBack - rules.surgeThreshold + rules.surgeBase;
            backToBack = 0;
        }
        base *= 1 + rules.comboMultiplier * combo;
        if (combo >= 2) base = Math.max(base, Math.log1p(combo * rules.comboMinimumLog));
        combo++;
        double multiplier = 1 + Math.max(0L, tick - rules.attackMarginTicks) *
            rules.attackIncreasePerSecond / rules.ticksPerSecond;
        attack += (long) (base * multiplier) + (long) (surge * multiplier);
        if (allClear) attack += (long) (rules.allClearAttack * multiplier);
    }

    void reset() {
        lines = combo = backToBack = 0;
        attack = 0;
    }

    public int backToBack() { return backToBack; }
    public int lines() { return lines; }
    public long attack() { return attack; }
}