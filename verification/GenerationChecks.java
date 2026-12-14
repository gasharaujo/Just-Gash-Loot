package net.gasharaujo.justgashloot;

/** Resource conservation, timing and interruption checks independent of Minecraft. */
public final class GenerationChecks {
    private static int checks;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    private static final class Fuel implements GenerationCycle.Fuel {
        int energy, lava;
        long feSpent, lavaSpent;
        Fuel(int energy, int lava) { this.energy = energy; this.lava = lava; }
        public boolean takeEnergy(int amount) { if (energy < amount || energy == 0 && GenerationBalance.current.energyPerCycle > 0) return false; energy -= amount; feSpent += amount; return true; }
        public boolean takeLava(int amount) { if (lava < amount || lava == 0 && GenerationBalance.current.lavaPerCycle > 0) return false; lava -= amount; lavaSpent += amount; return true; }
    }
    public static void main(String[] args) {
        int[] lavaTimes = {800, 400, 200, 100, 60, 40}, feTimes = {400, 200, 100, 60, 20, 4};
        for (boolean energy : new boolean[]{false, true}) {
            for (int speed = 0; speed <= 5; speed++) {
                var settings = new GenerationCycle.Settings(0, speed, 0, 0);
                var cycle = new GenerationCycle(); var fuel = new Fuel(energy ? 100000 : 0, energy ? 0 : 800);
                int ticks = energy ? feTimes[speed] : lavaTimes[speed];
                for (int tick = 1; tick <= ticks; tick++) check(cycle.tick(settings, fuel) == (tick == ticks), "Exact duration: " + energy + "/" + speed + "/" + tick);
                check((energy ? fuel.feSpent : fuel.lavaSpent) == (energy ? 100000 : 800), "Speed conserves resource cost per cycle");
                check(fuel.energy == 0 && fuel.lava == 0, "No resource overdraft");
                for (int upgrade = 1; upgrade <= 5; upgrade++) {
                    cycle = new GenerationCycle(); fuel = new Fuel(energy ? 4000000 : 0, energy ? 0 : 4000000);
                    settings = new GenerationCycle.Settings(upgrade, speed, 0, 0);
                    int completed = 0;
                    for (int tick = 0; tick < ticks * 32; tick++) if (cycle.tick(settings, fuel)) { completed++; cycle.next(settings); }
                    check(completed == 32, "Energy never alters speed");
                    check((energy ? fuel.feSpent : fuel.lavaSpent) == (energy ? 100000L : 800L) * 32 / (1 << upgrade), "Energy savings and prepaid credit survive cycle boundaries");
                    check(cycle.credit == 0 && cycle.work == 0, "No residual work after complete payment intervals");
                }
            }
        }
        var cycle = new GenerationCycle(); var settings = new GenerationCycle.Settings(0, 0, 0, 0);
        var fuel = new Fuel(0, 400);
        for (int i = 0; i < 400; i++) check(!cycle.tick(settings, fuel), "Half lava cycle remains incomplete");
        int paused = cycle.work;
        for (int i = 0; i < 1000; i++) check(!cycle.tick(settings, fuel) && cycle.work == paused, "No free progress while starved");
        fuel.energy = 50000;
        for (int i = 0; i < 200; i++) check(cycle.tick(settings, fuel) == (i == 199), "Mixed source preserves completed fraction");
        check(fuel.lavaSpent == 400 && fuel.feSpent == 50000, "Mixed cycle pays proportionate work in each source");
        cycle = new GenerationCycle(); settings = new GenerationCycle.Settings(0, 4, 0, 0); fuel = new Fuel(0, 100);
        cycle.tick(settings, fuel); check(fuel.lavaSpent == 13 && cycle.lavaThirds == 1, "First fractional lava charge");
        cycle.tick(settings, fuel); check(fuel.lavaSpent == 26 && cycle.lavaThirds == 2, "Second fractional lava charge");
        cycle.tick(settings, fuel); check(fuel.lavaSpent == 40 && cycle.lavaThirds == 0, "Fractional charge is conserved without float drift");
        cycle = new GenerationCycle(); settings = new GenerationCycle.Settings(5, 5, 0, 0); fuel = new Fuel(25000, 0);
        int completed = 0;
        for (int i = 0; i < 32; i++) if (cycle.tick(settings, fuel)) { completed++; cycle.next(settings); }
        check(completed == 8 && fuel.feSpent == 25000, "Fast cycles share one Energy T5 payment");
        check(!cycle.tick(settings, fuel), "Paid work cannot repeat after credit expires");
        cycle = new GenerationCycle(); settings = new GenerationCycle.Settings(0, 5, 0, 0); fuel = new Fuel(24999, 20);
        cycle.tick(settings, fuel); check(fuel.energy == 24999 && fuel.lava == 0 && !cycle.paidWithEnergy, "Insufficient full FE charge falls back to lava without partial withdrawal");
        check(checks > 3000, "Clock exercised across resource and tier combinations");
        var defaults = GenerationBalance.DEFAULT;
        try {
            GenerationBalance.current = new GenerationBalance(700, 130, 3, new int[]{1, 3, 4, 8, 16, 32},
                    new int[]{13, 13, 13, 13, 13, 13}, new int[]{7, 7, 7, 7, 7, 7},
                    new int[]{1, 4, 3, 5, 6, 8}, new int[]{0, 9, 5, 15, 50, 100});
            for (boolean energy : new boolean[]{true, false}) {
                cycle = new GenerationCycle(); fuel = new Fuel(energy ? 700 : 0, energy ? 0 : 130);
                settings = new GenerationCycle.Settings(0, 0, 1, 1);
                int duration = energy ? 7 : 13;
                for (int i = 1; i <= duration; i++) check(cycle.tick(settings, fuel) == (i == duration), "Custom non-divisor timing is exact");
                check(fuel.feSpent == (energy ? 700 : 0) && fuel.lavaSpent == (energy ? 0 : 130), "Custom resource costs conserve a whole cycle");
                check(cycle.rolls() == 4 && cycle.luck() == 9, "Custom quantity and quality rates reach the roll settings");
            }
            cycle = new GenerationCycle(); fuel = new Fuel(10000, 0); settings = new GenerationCycle.Settings(1, 0, 0, 0);
            int rolls = 0;
            for (int i = 0; i < 21; i++) if (cycle.tick(settings, fuel)) { rolls++; cycle.next(settings); }
            check(rolls == 3 && fuel.feSpent == 700, "Custom Energy interval grants the configured economy without slowing cycles");
            GenerationBalance.current = new GenerationBalance(101, 17, 1, defaults.intervals,
                    new int[]{7,7,7,7,7,7}, new int[]{13,13,13,13,13,13}, defaults.rolls, defaults.luck);
            for (boolean energy : new boolean[]{true, false}) {
                cycle = new GenerationCycle(); fuel = new Fuel(energy ? 101000 : 0, energy ? 0 : 17000);
                settings = new GenerationCycle.Settings(0, 0, 0, 0); rolls = 0;
                for (int i = 0; i < (energy ? 13 : 7) * 1000; i++) if (cycle.tick(settings, fuel)) { rolls++; cycle.next(settings); }
                check(rolls == 1000 && (energy ? fuel.feSpent == 101000 : fuel.lavaSpent == 17000), "Fractional custom charges conserve fuel across 1000 cycles");
                check(cycle.energyFraction >= 0 && cycle.lavaFraction >= 0, "Persisted fractional charges never become negative from rounding");
            }
            GenerationBalance.current = new GenerationBalance(700, 130, 3, defaults.intervals,
                    new int[]{13,13,13,13,13,13}, new int[]{7,7,7,7,7,7}, defaults.rolls, defaults.luck);
            cycle = new GenerationCycle(); fuel = new Fuel(10000, 0); settings = new GenerationCycle.Settings(0, 0, 0, 0);
            cycle.tick(settings, fuel); GenerationBalance.current = defaults;
            check(cycle.balance.feTicks[0] == 7, "Config reload preserves the current cycle snapshot");
            for (int i = 0; i < 6; i++) cycle.tick(settings, fuel);
            cycle.next(settings);
            check(cycle.balance.sameRates(defaults), "Config reload applies at the next cycle boundary");
            GenerationBalance.current = new GenerationBalance(0, 0, 1, defaults.intervals, defaults.lavaTicks, defaults.feTicks, defaults.rolls, defaults.luck);
            cycle = new GenerationCycle(); fuel = new Fuel(0, 0); settings = new GenerationCycle.Settings(0, 5, 0, 0);
            for (int i = 0; i < 4; i++) check(cycle.tick(settings, fuel) == (i == 3), "Explicit zero consumption permits free operation");
            check(fuel.feSpent == 0 && fuel.lavaSpent == 0, "Zero consumption never withdraws resources");
            GenerationBalance.current = new GenerationBalance(24000, 800, 1, defaults.intervals, defaults.lavaTicks,
                    defaults.feTicks, defaults.rolls, defaults.luck, new GenerationBalance.Multipliers(2, 0.5));
            for (boolean usesEnergy : new boolean[]{false, true}) {
                var scaledCycle = new GenerationCycle();
                var scaledFuel = new Fuel(usesEnergy ? 24000 : 0, 800);
                int ticks = usesEnergy ? 200 : 400;
                for (int i = 1; i <= ticks; i++)
                    check(scaledCycle.tick(new GenerationCycle.Settings(0, 0, 0, 0), scaledFuel) == (i == ticks), "Base speed scales the cycle duration");
                check(usesEnergy ? scaledFuel.feSpent == 12000 : scaledFuel.lavaSpent == 400, "Base consumption scales the total cost of the faster cycle");
            }
        } finally { GenerationBalance.current = defaults; }
        System.out.println("PASS: " + checks + " generation checks");
    }
}
