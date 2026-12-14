package net.gasharaujo.justgashloot;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** World/server config, synchronized by Forge. No optional mod is needed. */
final class ModConfiguration {
    static final ForgeConfigSpec SPEC;
    static final ForgeConfigSpec.IntValue ENERGY, ENERGY_CAPACITY, LAVA, CAPTURES;
    private static final ForgeConfigSpec.DoubleValue BASE_LOOT, BASE_SPEED, BASE_CONSUMPTION;
    private static final ForgeConfigSpec.ConfigValue<String> LIQUID_FUEL;
    private static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> BLACKLIST, WHITELIST, ENCHANTMENTS, RATES, SURCHARGES, MATERIALS;
    private static final ForgeConfigSpec.BooleanValue LEGACY_CONSUMPTION, LEGACY_RECIPES;
    static final ForgeConfigSpec.IntValue[] INTERVAL = new ForgeConfigSpec.IntValue[6], LAVA_TICKS = new ForgeConfigSpec.IntValue[6],
            FE_TICKS = new ForgeConfigSpec.IntValue[6], ROLLS = new ForgeConfigSpec.IntValue[6], LUCK = new ForgeConfigSpec.IntValue[6];
    static {
        var b = new ForgeConfigSpec.Builder();
        b.push("generation");
        BASE_LOOT = b.comment("Base multiplier for all rolled loot. 0.5 keeps each rolled stack with 50% probability.")
                .defineInRange("baseLootMultiplier", 0.5, 0, 100);
        BASE_SPEED = b.comment("Multiplies cycle speed for both fuels, at most one cycle per tick.")
                .defineInRange("baseSpeedMultiplier", 1.0, 0.01, 100);
        BASE_CONSUMPTION = b.comment("Multiplies the base FE and liquid cost per cycle, before the Energy upgrade.")
                .defineInRange("baseConsumptionMultiplier", 1.0, 0, 100);
        LIQUID_FUEL = b.comment("Source fluid ID. A missing fluid disables liquid fueling until it is installed or the config changes.")
                .define("liquidFuel", LootPolicy.LAVA, LootPolicy::validLiquid);
        RATES = b.comment("Item or #item-tag multipliers, e.g. [\"minecraft:diamond=0.5\"]. Exact items win; otherwise the first matching tag applies.")
                .defineListAllowEmpty(java.util.List.of("lootMultipliers"), java.util.List.<String>of(), LootPolicy::validMultiplier);
        b.pop().push("voidFilter");
        BLACKLIST = b.comment("Server-wide blacklist of item IDs and #item-tag IDs.")
                .defineListAllowEmpty(java.util.List.of("blacklist"), java.util.List.<String>of(), LootPolicy::validRule);
        WHITELIST = b.comment("Item IDs and #item-tag IDs that override both server and machine blacklists.")
                .defineListAllowEmpty(java.util.List.of("whitelist"), java.util.List.<String>of(), LootPolicy::validRule);
        ENCHANTMENTS = b.comment("Enchantments that override both blacklists, e.g. [\"minecraft:looting=3\"]. Omit the level to match any level. Books and applied enchantments match.")
                .defineListAllowEmpty(java.util.List.of("enchantmentWhitelist"), java.util.List.<String>of(), LootPolicy::validEnchantment);
        b.pop();
        b.comment("Base resource cost per complete cycle, before the Energy upgrade. Zero allows a free source.").push("consumption");
        LEGACY_CONSUMPTION = b.comment("Restore the 24,000 FE base and disable table surcharges.")
                .define("legacyConsumption", false);
        SURCHARGES = b.comment("Rules: item/tag/table ID multiplier=VALUE or total=VALUE. Matching multipliers are summed. The largest matching total overrides them. k, m and b are supported.")
                .defineListAllowEmpty("surcharges", ConsumptionRules.DEFAULT, ConsumptionRules::valid);
        ENERGY = b.defineInRange("energyPerCycle", 100000, 0, 1000000);
        ENERGY_CAPACITY = b.comment("Energy storage capacity in FE. Existing stored energy is preserved if this is reduced.")
                .defineInRange("energyCapacity", LootRules.DEFAULT_ENERGY_CAPACITY, 1, Integer.MAX_VALUE);
        LAVA = b.defineInRange("lavaPerCycle", 800, 0, 1000000);
        b.pop().push("recipes");
        LEGACY_RECIPES = b.comment("Use redstone in place of the generator materials.")
                .define("legacyRecipes", false);
        MATERIALS = b.comment("Item IDs or #item tags. An empty list uses #justgashloot:lootgenerator_materials. Otherwise this list replaces it for crafting.")
                .defineListAllowEmpty("lootgeneratorMaterials", java.util.List.<String>of(), LootPolicy::validRule);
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
    static void register(IEventBus bus) {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC, "justgashloot-server.toml");
        bus.addListener((ModConfigEvent.Loading event) -> apply(event));
        bus.addListener((ModConfigEvent.Reloading event) -> apply(event));
        bus.addListener((ModConfigEvent.Unloading event) -> {
            if (event.getConfig().getSpec() == SPEC) {
                GenerationBalance.current = GenerationBalance.DEFAULT;
                LootRules.energyCapacity = LootRules.DEFAULT_ENERGY_CAPACITY;
                ConsumptionRules.current = new ConsumptionRules(false, ConsumptionRules.DEFAULT);
                GeneratorMaterials.configure(false, java.util.List.of());
                LootPolicy.current = LootPolicy.DEFAULT;
            }
        });
    }
    private static int[] values(ForgeConfigSpec.IntValue[] values) { return java.util.Arrays.stream(values).mapToInt(ForgeConfigSpec.IntValue::get).toArray(); }
    private static void apply(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) return;
        LootRules.energyCapacity = ENERGY_CAPACITY.get();
        ConsumptionRules.current = new ConsumptionRules(LEGACY_CONSUMPTION.get(), SURCHARGES.get());
        GeneratorMaterials.configure(LEGACY_RECIPES.get(), MATERIALS.get());
        GenerationBalance.current = new GenerationBalance(LEGACY_CONSUMPTION.get() ? 24000 : ENERGY.get(), LAVA.get(), CAPTURES.get(),
                values(INTERVAL), values(LAVA_TICKS), values(FE_TICKS), values(ROLLS), values(LUCK),
                new GenerationBalance.Multipliers(BASE_SPEED.get(), BASE_CONSUMPTION.get()));
        LootPolicy.current = new LootPolicy(BASE_LOOT.get(), LIQUID_FUEL.get(), BLACKLIST.get(), WHITELIST.get(), ENCHANTMENTS.get(), RATES.get());
    }
}
