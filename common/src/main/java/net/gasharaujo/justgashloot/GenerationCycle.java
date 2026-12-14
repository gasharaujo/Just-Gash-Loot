package net.gasharaujo.justgashloot;

/** Server clock. Fractional accounting also supports custom, non-divisor cycle times. */
public final class GenerationCycle {
    public static final int WORK = 2400;
    public static final int[] LAVA_TICKS = {800, 400, 200, 100, 60, 40};
    public static final int[] FE_TICKS = {400, 200, 100, 60, 20, 4};
    public static final int[] ROLLS = {1, 2, 3, 5, 6, 8};
    public static final int[] LUCK = {0, 1, 5, 15, 50, 100};
    public record Settings(int energy, int speed, int quantity, int quality) {
        public Settings {
            if (energy < 0 || energy > 5 || speed < 0 || speed > 5 || quantity < 0 || quantity > 5 || quality < 0 || quality > 5)
                throw new IllegalArgumentException("Invalid upgrade tier");
        }
        public int interval() { return 1 << energy; }
    }
    public interface Fuel {
        // A zero fractional charge still requires an available source, unless its configured cost is zero.
        boolean takeEnergy(int amount);
        boolean takeLava(int amount);
    }
    public Settings settings;
    public int work, credit, lavaThirds;
    public boolean paidWithEnergy;
    public transient boolean advanced;
    GenerationBalance balance;
    double workFraction, energyFraction, lavaFraction;

    /** Returns true exactly once for a completed cycle. No fuel means no progress. */
    public boolean tick(Settings installed, Fuel fuel) {
        return tick(installed, fuel, GenerationBalance.current);
    }
    boolean tick(Settings installed, Fuel fuel, GenerationBalance rates) {
        advanced = false;
        if (settings == null || work == 0 && credit == 0) { settings = installed; balance = rates; }
        if (balance == null) { balance = rates; lavaFraction = lavaThirds / 3.0; }
        if (credit == 0) {
            double feCharge = energyFraction + balance.cost(true) / balance.ticks(true, settings.speed);
            int fe = (int) Math.floor(feCharge + 1e-9);
            if (fuel.takeEnergy(fe)) { paidWithEnergy = true; energyFraction = Math.max(0, feCharge - fe); }
            else {
                double charge = lavaFraction + balance.cost(false) / balance.ticks(false, settings.speed);
                int amount = (int) Math.floor(charge + 1e-9);
                if (!fuel.takeLava(amount)) return false;
                lavaFraction = Math.max(0, charge - amount);
                lavaThirds = (int) Math.round(lavaFraction * 3);
                paidWithEnergy = false;
            }
            credit = balance.intervals[settings.energy];
        }
        credit--;
        advanced = true;
        double step = workFraction + (double) WORK / balance.ticks(paidWithEnergy, settings.speed);
        int whole = (int) Math.floor(step + 1e-9);
        workFraction = Math.max(0, step - whole); work += whole;
        if (work < WORK) return false;
        work -= WORK;
        return true;
    }
    /** Call after consuming this cycle's settings for the loot roll. */
    public void next(Settings installed) {
        next(installed, GenerationBalance.current);
    }
    void next(Settings installed, GenerationBalance rates) {
        if (!installed.equals(settings) || !balance.sameRates(rates)) {
            credit = 0; settings = installed; balance = rates;
            work = 0; workFraction = energyFraction = lavaFraction = 0; lavaThirds = 0;
        }
    }
    public int rolls() { return balance.rolls[settings.quantity]; }
    public int luck() { return balance.luck[settings.quality]; }
    public void reset() { work = credit = lavaThirds = 0; settings = null; balance = null; workFraction = energyFraction = lavaFraction = 0; }
}
