package net.gasharaujo.justgashloot;

import com.google.gson.Gson;
import java.util.UUID;

/** Additive persistence: old machines simply have no generation data. */
final class MachineMemory {
    private static final Gson JSON = new Gson();
    String table = "", ownerName = "", key = "";
    int keyCount = 1;
    String liquidId = LootPolicy.LAVA;
    UUID owner;
    boolean paused;
    GenerationCycle cycle = new GenerationCycle();
    java.util.List<String> voidRules = new java.util.ArrayList<>();
    java.util.List<String> voidAllowed = new java.util.ArrayList<>();
    String encode() { return JSON.toJson(this); }
    static MachineMemory decode(String value) {
        if (value.isEmpty()) return new MachineMemory();
        try {
            MachineMemory result = JSON.fromJson(value, MachineMemory.class);
            if (result == null) return new MachineMemory();
            if (!LootPolicy.validLiquid(result.liquidId)) result.liquidId = LootPolicy.LAVA;
            result.voidRules = VoidRules.restore(result.voidRules);
            result.voidAllowed = VoidRules.restore(result.voidAllowed, true);
            if (result.table == null || result.table.length() > 256 || !LootRuntime.validId(result.table)) result.table = "";
            if (result.ownerName == null || result.ownerName.length() > 16) result.ownerName = "";
            if (result.key == null || !LootRuntime.validId(result.key)) result.key = "";
            result.keyCount = Math.max(1, Math.min(64, result.keyCount));
            if (result.cycle == null) result.cycle = new GenerationCycle();
            GenerationCycle c = result.cycle;
            if (c.balance != null) c.balance = c.balance.validated();
            if (c.work < 0 || c.work >= GenerationCycle.WORK || c.credit < 0 || c.credit > 65535 || c.lavaThirds < 0 || c.lavaThirds > 3
                    || !validFraction(c.workFraction) || !validFraction(c.energyFraction) || !validFraction(c.lavaFraction)
                    || c.settings == null && c.credit != 0) result.cycle = new GenerationCycle();
            return result;
        } catch (RuntimeException error) { return new MachineMemory(); }
    }
    private static boolean validFraction(double value) { return Double.isFinite(value) && value >= 0 && value < 1; }
}
