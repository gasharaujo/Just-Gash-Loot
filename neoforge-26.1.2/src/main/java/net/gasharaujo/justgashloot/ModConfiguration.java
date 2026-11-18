package net.gasharaujo.justgashloot;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.bus.api.IEventBus;

/** World/server config, synchronized by NeoForge. No optional mod is needed. */
final class ModConfiguration {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.IntValue ENERGY, LAVA, CAPTURES;
    static final ModConfigSpec.IntValue[] INTERVAL = new ModConfigSpec.IntValue[6], LAVA_TICKS = new ModConfigSpec.IntValue[6],
            FE_TICKS = new ModConfigSpec.IntValue[6], ROLLS = new ModConfigSpec.IntValue[6], LUCK = new ModConfigSpec.IntValue[6];
    static {
        var b = new ModConfigSpec.Builder();
        b.comment("Base resource cost per complete cycle, before the Energy upgrade. Zero allows a free source.").push("consumption");
        ENERGY = b.defineInRange("energyPerCycle", 24000, 0, 1000000);
        LAVA = b.defineInRange("lavaPerCycle", 800, 0, 1000000);
        b.pop().push("tablet");
        CAPTURES = b.comment("Distinct sources of the same loot table needed per player. Repeated clicks do not count. Existing learned tables are preserved.")
                .defineInRange("capturesRequired", 1, 1, 10000);
        b.pop().comment("Tier 0 means no upgrade. Duration is in ticks (20 ticks = 1 second).").push("upgrades");
        var d = GenerationBalance.DEFAULT;
        for (int i = 0; i < 6; i++) {
            b.push("tier" + i);
            INTERVAL[i] = b.comment("Active ticks granted by each resource payment (Energy upgrade).").defineInRange("energyInterval", d.intervals[i], 1, 65536);
            LAVA_TICKS[i] = b.defineInRange("lavaCycleTicks", d.lavaTicks[i], 1, 72000);
            FE_TICKS[i] = b.defineInRange("energyCycleTicks", d.feTicks[i], 1, 72000);
            ROLLS[i] = b.comment("Independent loot rolls per cycle (Quantity upgrade).").defineInRange("quantityRolls", d.rolls[i], 1, 1024);
            LUCK[i] = b.comment("Additional luck (Quality upgrade).").defineInRange("qualityLuck", d.luck[i], 0, 100000);
            b.pop();
        }
        b.pop(); SPEC = b.build();
    }
    static void register(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "justgashloot-server.toml");
        bus.addListener((ModConfigEvent.Loading event) -> apply(event));
        bus.addListener((ModConfigEvent.Reloading event) -> apply(event));
        bus.addListener((ModConfigEvent.Unloading event) -> { if (event.getConfig().getSpec() == SPEC) GenerationBalance.current = GenerationBalance.DEFAULT; });
    }
    private static int[] values(ModConfigSpec.IntValue[] values) { return java.util.Arrays.stream(values).mapToInt(ModConfigSpec.IntValue::get).toArray(); }
    private static void apply(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) GenerationBalance.current = new GenerationBalance(ENERGY.get(), LAVA.get(), CAPTURES.get(),
                values(INTERVAL), values(LAVA_TICKS), values(FE_TICKS), values(ROLLS), values(LUCK));
    }
}
