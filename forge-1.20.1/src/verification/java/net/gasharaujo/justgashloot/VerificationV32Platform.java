package net.gasharaujo.justgashloot;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

final class VerificationV32Platform {
    static ServerPlayer chestPlayer(ServerLevel level) {
        return new ServerPlayer(level.getServer(), level,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "JglCoreTest"));
    }

    static int openChest(ServerLevel level, BlockPos pos, ServerPlayer player) {
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        var chest = (ChestBlockEntity) level.getBlockEntity(pos);
        chest.setLootTable(LootRuntime.id("justgashloot:chests/core_test"), 311L);
        chest.unpackLootTable(player);
        int count = 0;
        for (int slot = 0; slot < chest.getContainerSize(); slot++)
            if (chest.getItem(slot).is(ModContent.CORE.get())) count += chest.getItem(slot).getCount();
        chest.clearContent();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        return count;
    }

    static void recipe(ServerLevel level) {
        var recipe = new GeneratorRecipe(LootRuntime.id("justgashloot:loot_generator"));
        var tablet = new ItemStack(LootRuntime.lootItem("justgashloot:loot_tablet"));
        VerificationMod.name(tablet, "Reusable test tablet");
        var current = grid(Items.ECHO_SHARD, tablet);
        var old = grid(Items.REDSTONE, tablet);
        VerificationChecks.check(recipe.matches(current, level) && !recipe.matches(old, level)
                        && Platform.sameItem(recipe.getRemainingItems(current).get(4), tablet),
                "Generator recipe uses the material tag and returns the same tablet");
        try {
            GeneratorMaterials.configure(true, java.util.List.of());
            VerificationChecks.check(!recipe.matches(current, level) && recipe.matches(old, level), "Legacy crafting restores redstone");
            GeneratorMaterials.configure(false, java.util.List.of("#minecraft:planks"));
            VerificationChecks.check(recipe.matches(grid(Items.BIRCH_PLANKS, tablet), level) && !recipe.matches(current, level),
                    "Server config can replace the generator material tag with custom tags");
        } finally { GeneratorMaterials.configure(false, java.util.List.of()); }
    }
    private static net.minecraft.world.inventory.CraftingContainer grid(Item material, ItemStack tablet) {
        var input = new net.minecraft.world.inventory.TransientCraftingContainer(new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player player) { return true; }
            @Override public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) { return ItemStack.EMPTY; }
        }, 3, 3);
        setGrid(input, material, tablet);
        return input;
    }
    private static void setGrid(net.minecraft.world.inventory.CraftingContainer input, Item material, ItemStack tablet) {
        Item[] pattern = {Items.IRON_INGOT, material, Items.IRON_INGOT, Items.CHEST, tablet.getItem(),
                Items.CHEST, Items.IRON_INGOT, material, Items.IRON_INGOT};
        for (int i = 0; i < pattern.length; i++) input.setItem(i, i == 4 ? tablet : new ItemStack(pattern[i]));
    }
}
