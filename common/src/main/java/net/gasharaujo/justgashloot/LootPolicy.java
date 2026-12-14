package net.gasharaujo.justgashloot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

final class LootPolicy {
    static final String LAVA = "minecraft:lava";
    static final LootPolicy DEFAULT = new LootPolicy(0.5, LAVA, List.of(), List.of(), List.of(), List.of());
    static volatile LootPolicy current = DEFAULT;

    private final double base;
    final String liquidFuel;
    private final List<String> blacklist, whitelist;
    private final Map<String, Double> itemRates = new LinkedHashMap<>(), tagRates = new LinkedHashMap<>();
    private final List<VoidRules.EnchantmentRule> enchantments = new ArrayList<>();

    LootPolicy(double base, String liquidFuel, List<? extends String> blacklist, List<? extends String> whitelist,
               List<? extends String> enchantments, List<? extends String> rates) {
        this.base = base;
        this.liquidFuel = VoidRules.normalize(liquidFuel);
        this.blacklist = blacklist.stream().map(VoidRules::normalize).distinct().toList();
        this.whitelist = whitelist.stream().map(VoidRules::normalize).distinct().toList();
        for (String entry : enchantments) this.enchantments.add(VoidRules.EnchantmentRule.parse(entry));
        for (String entry : rates) {
            int split = entry.indexOf('=');
            String id = VoidRules.normalize(entry.substring(0, split));
            double multiplier = Double.parseDouble(entry.substring(split + 1).strip());
            (id.startsWith("#") ? tagRates : itemRates).put(id, multiplier);
        }
    }

    boolean discards(ItemStack stack, List<String> machineRules) { return discards(stack, machineRules, List.of()); }

    boolean discards(ItemStack stack, List<String> machineRules, List<String> allowed) {
        if ((!blacklist.isEmpty() && FilterPlatform.matches(stack, blacklist)) || FilterPlatform.matches(stack, machineRules)) {
            if (FilterPlatform.matches(stack, whitelist)) return false;
            for (String rule : allowed) {
                if (rule.startsWith("@")) {
                    VoidRules.EnchantmentRule enchantment = VoidRules.EnchantmentRule.parse(rule.substring(1));
                    if (Platform.hasEnchantment(stack, enchantment.id(), enchantment.level())) return false;
                } else if (FilterPlatform.matches(stack, List.of(rule))) return false;
            }
            for (VoidRules.EnchantmentRule enchantment : enchantments) {
                if (Platform.hasEnchantment(stack, enchantment.id(), enchantment.level())) return false;
            }
            return true;
        }
        return false;
    }

    double multiplier(ItemStack stack) {
        Double exact = itemRates.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        if (exact != null) return base * exact;
        for (var entry : tagRates.entrySet()) {
            if (FilterPlatform.matchesTag(stack, entry.getKey())) return base * entry.getValue();
        }
        return base;
    }

    long scaledAmount(ItemStack stack, RandomSource random) {
        double multiplier = multiplier(stack);
        // Roll for an entire stack so a fractional multiplier changes the drop chance.
        long copies = (long) multiplier;
        if (multiplier > copies && random.nextDouble() < multiplier - copies) copies++;
        return copies * stack.getCount();
    }

    static boolean validRule(Object value) {
        return value instanceof String text && !VoidRules.normalize(text).isEmpty();
    }
    static boolean validLiquid(Object value) {
        return validRule(value) && !VoidRules.normalize((String) value).startsWith("#");
    }
    static boolean validEnchantment(Object value) {
        if (!(value instanceof String text)) return false;
        try { VoidRules.EnchantmentRule.parse(text); return true; }
        catch (IllegalArgumentException invalid) { return false; }
    }
    static boolean validMultiplier(Object value) {
        if (!(value instanceof String text)) return false;
        int split = text.indexOf('=');
        if (split < 0 || !validRule(text.substring(0, split))) return false;
        try {
            double multiplier = Double.parseDouble(text.substring(split + 1).strip());
            return Double.isFinite(multiplier) && multiplier >= 0 && multiplier <= 100;
        } catch (NumberFormatException invalid) { return false; }
    }

}
