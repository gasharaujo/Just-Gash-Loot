package net.gasharaujo.justgashloot;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

public final class TrialKeys {
    public static final TagKey<Item> ALL = TagKey.create(Registries.ITEM, LootRuntime.id("justgashloot:trial_keys"));
    private TrialKeys() {}
    public static boolean accepts(ItemStack stack) {
        if (stack.is(ALL)) return true;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return id.equals("minecraft:trial_key") || id.equals("minecraft:ominous_trial_key");
    }
    static String vanillaRequirement(String table) {
        if (table.equals("minecraft:chests/trial_chambers/reward_ominous")) return "minecraft:ominous_trial_key";
        if (table.equals("minecraft:chests/trial_chambers/reward")) return "minecraft:trial_key";
        return "";
    }
    static boolean matches(ItemStack stack, String required, int count) {
        return !stack.isEmpty() && stack.getCount() >= count && (required.isEmpty() ? accepts(stack)
                : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(required));
    }
}
