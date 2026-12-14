package net.gasharaujo.justgashloot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
public final class Platform {
    private Platform() {}
    public static boolean sameItem(ItemStack a, ItemStack b) { return ItemStack.isSameItemSameComponents(a, b); }
    public static boolean clientSide(Level level) { return level.isClientSide(); }
    public static void open(Player player, LootEntity machine) { if (player instanceof ServerPlayer server) server.openMenu(machine, machine.getBlockPos()); }
    public static boolean sccLoaded() { return net.neoforged.fml.ModList.get().isLoaded("scc"); }

    static net.minecraft.world.level.material.Fluid fluid(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.FLUID.getValue(LootRuntime.id(id));
    }

    static boolean hasEnchantment(ItemStack stack, String id, int level) {
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, LootRuntime.id(id));
        var applied = stack.getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
        var stored = stack.getOrDefault(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
        return matchesEnchantment(applied, key, level) || matchesEnchantment(stored, key, level);
    }
    private static boolean matchesEnchantment(net.minecraft.world.item.enchantment.ItemEnchantments enchantments,
            net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key, int level) {
        for (var entry : enchantments.entrySet()) {
            if (entry.getKey().is(key) && (level == 0 || entry.getIntValue() >= level)) return true;
        }
        return false;
    }

    static void drop(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.ItemStack stack, boolean thrownFromHand) {
        player.drop(stack, thrownFromHand, net.minecraft.util.Prediction.SERVER_ONLY);
    }
}
