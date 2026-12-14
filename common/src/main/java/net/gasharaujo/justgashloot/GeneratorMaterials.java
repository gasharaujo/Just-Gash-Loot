package net.gasharaujo.justgashloot;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class GeneratorMaterials {
    private static final String TAG = "#justgashloot:lootgenerator_materials";
    private static volatile List<String> rules = List.of(TAG);

    static void configure(boolean legacy, List<? extends String> materials) {
        rules = legacy ? List.of("minecraft:redstone")
                : materials.isEmpty() ? List.of(TAG) : materials.stream().map(VoidRules::normalize).toList();
    }

    static boolean matches(ItemStack stack) {
        return stack != null && !stack.isEmpty() && FilterPlatform.matches(stack, rules);
    }

    static Stream<Item> items() {
        return BuiltInRegistries.ITEM.stream().filter(item -> item != Items.AIR && matches(new ItemStack(item)));
    }
}
