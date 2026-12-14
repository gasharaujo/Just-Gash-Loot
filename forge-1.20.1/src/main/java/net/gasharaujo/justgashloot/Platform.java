package net.gasharaujo.justgashloot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
public final class Platform {
    private Platform() {}
    public static boolean sameItem(ItemStack a, ItemStack b) { return ItemStack.isSameItemSameTags(a, b); }
    public static boolean clientSide(Level level) { return level.isClientSide; }
    public static void open(Player player, LootEntity machine) { if (player instanceof ServerPlayer server) net.minecraftforge.network.NetworkHooks.openScreen(server, machine, machine.getBlockPos()); }
    public static boolean sccLoaded() { return false; }

    static net.minecraft.world.level.material.Fluid fluid(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.FLUID.get(LootRuntime.id(id));
    }

    static boolean hasEnchantment(ItemStack stack, String id, int level) {
        var enchantment = net.minecraft.core.registries.BuiltInRegistries.ENCHANTMENT.get(LootRuntime.id(id));
        if (enchantment == null) return false;
        int actual = net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantments(stack).getOrDefault(enchantment, 0);
        return actual > 0 && (level == 0 || actual == level);
    }

    static void drop(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.ItemStack stack, boolean thrownFromHand) {
        player.drop(stack, thrownFromHand);
    }
}
