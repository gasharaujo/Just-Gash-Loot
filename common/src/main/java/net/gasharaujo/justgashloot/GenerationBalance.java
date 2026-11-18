package net.gasharaujo.justgashloot;

import java.util.Arrays;

/** Server-authoritative balance. Machines snapshot it at cycle boundaries. */
public final class GenerationBalance {
    public static final GenerationBalance DEFAULT = new GenerationBalance(24000, 800, 1,
            new int[]{1, 2, 4, 8, 16, 32}, new int[]{800, 400, 200, 100, 60, 40},
            new int[]{400, 200, 100, 60, 20, 4}, new int[]{1, 2, 3, 5, 6, 8}, new int[]{0, 1, 5, 15, 50, 100});
    public static volatile GenerationBalance current = DEFAULT;
    final int energyPerCycle, lavaPerCycle, capturesRequired;
    final int[] intervals, lavaTicks, feTicks, rolls, luck;

    public GenerationBalance(int energy, int lava, int captures, int[] intervals, int[] lavaTicks, int[] feTicks, int[] rolls, int[] luck) {
        if (energy < 0 || energy > 1000000 || lava < 0 || lava > 1000000 || captures < 1 || captures > 10000)
            throw new IllegalArgumentException("Invalid consumption or capture requirement");
        this.energyPerCycle = energy; this.lavaPerCycle = lava; this.capturesRequired = captures;
        this.intervals = checked(intervals, 1, 65536); this.lavaTicks = checked(lavaTicks, 1, 72000);
        this.feTicks = checked(feTicks, 1, 72000); this.rolls = checked(rolls, 1, 1024); this.luck = checked(luck, 0, 100000);
    }
    private static int[] checked(int[] values, int min, int max) {
        if (values == null || values.length != 6 || Arrays.stream(values).anyMatch(v -> v < min || v > max))
            throw new IllegalArgumentException("Expected six valid tier values");
        return values.clone();
    }
    GenerationBalance validated() { return new GenerationBalance(energyPerCycle, lavaPerCycle, capturesRequired, intervals, lavaTicks, feTicks, rolls, luck); }
    boolean sameRates(GenerationBalance other) {
        return other != null && energyPerCycle == other.energyPerCycle && lavaPerCycle == other.lavaPerCycle
                && Arrays.equals(intervals, other.intervals) && Arrays.equals(lavaTicks, other.lavaTicks)
                && Arrays.equals(feTicks, other.feTicks) && Arrays.equals(rolls, other.rolls) && Arrays.equals(luck, other.luck);
    }
}
