package net.gasharaujo.justgashloot;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

final class VerificationV32Platform {
    static ServerPlayer chestPlayer(ServerLevel level) {
        return new ServerPlayer(level.getServer(), level,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "JglCoreTest"), ClientInformation.createDefault());
    }

    static int openChest(ServerLevel level, BlockPos pos, ServerPlayer player) {
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        var chest = (ChestBlockEntity) level.getBlockEntity(pos);
        chest.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, LootRuntime.id("justgashloot:chests/core_test")), 311L);
        chest.unpackLootTable(player);
        int count = 0;
        for (int slot = 0; slot < chest.getContainerSize(); slot++)
            if (chest.getItem(slot).is(ModContent.CORE.get())) count += chest.getItem(slot).getCount();
        chest.clearContent();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        return count;
    }

    static void recipe(ServerLevel level) {
        var recipe = new GeneratorRecipe();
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
    private static net.minecraft.world.item.crafting.CraftingInput grid(Item material, ItemStack tablet) {
        return net.minecraft.world.item.crafting.CraftingInput.of(3, 3, java.util.List.of(
                new ItemStack(Items.IRON_INGOT), new ItemStack(material), new ItemStack(Items.IRON_INGOT),
                new ItemStack(Items.CHEST), tablet, new ItemStack(Items.CHEST),
                new ItemStack(Items.IRON_INGOT), new ItemStack(material), new ItemStack(Items.IRON_INGOT)));
    }
}
