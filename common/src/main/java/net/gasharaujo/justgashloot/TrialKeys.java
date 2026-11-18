package net.gasharaujo.justgashloot;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class TrialKeys {
    public static final TagKey<Item> ALL = TagKey.create(Registries.ITEM, LootRuntime.id("justgashloot:trial_keys"));
    private TrialKeys() {}
    public static boolean accepts(ItemStack stack) { return stack.is(Items.TRIAL_KEY) || stack.is(Items.OMINOUS_TRIAL_KEY) || stack.is(ALL); }
    static String vanillaRequirement(String table) {
        if (table.equals("minecraft:chests/trial_chambers/reward_ominous")) return "minecraft:ominous_trial_key";
        if (table.equals("minecraft:chests/trial_chambers/reward")) return "minecraft:trial_key";
        return "";
    }
    static boolean matches(ItemStack stack, String required, int count) {
        return !stack.isEmpty() && stack.getCount() >= count && (required.isEmpty() ? accepts(stack)
                : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(required));
    }
}
