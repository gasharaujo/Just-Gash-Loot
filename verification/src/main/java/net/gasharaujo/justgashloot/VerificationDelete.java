package net.gasharaujo.justgashloot;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

final class VerificationDelete {
    static void run(ServerLevel level) {
        var pos = new BlockPos(32, 80, 0);
        level.setBlockAndUpdate(pos, ModContent.BLOCK.get().defaultBlockState());
        var machine = (LootEntity) level.getBlockEntity(pos);
        machine.outputs.clear();
        machine.addGeneratedLoot(new ItemStack(Items.EMERALD), Long.MAX_VALUE);
        machine.addGeneratedLoot(new ItemStack(Items.DIAMOND), 10);
        var upgrade = ModContent.ALL_ITEMS.stream().map(java.util.function.Supplier::get)
                .filter(item -> item instanceof UpgradeItem u && u.category == UpgradeItem.Category.ENERGY && u.tier == 1).findFirst().orElseThrow();
        machine.upgrades.setItem(0, new ItemStack(upgrade));
        machine.setPaused(true);
        var player = VerificationMod.player(level, "JglDelete"); player.setPos(32.5, 80.5, .5);
        player.getInventory().clearContent(); player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 37));
        var menu = new LootMenu(82, player.getInventory(), machine); player.containerMenu = menu;
        menu.setCarried(new ItemStack(Items.APPLE, 3));
        for (int invalid : new int[]{-1, 37, 40, 77, 127, Integer.MIN_VALUE, Integer.MAX_VALUE})
            VerificationChecks.check(!menu.clickMenuButton(player, invalid), "Delete rejects invalid button " + invalid);
        player.setPos(100, 80, 0);
        VerificationChecks.check(!menu.clickMenuButton(player, LootMenu.DELETE_OUTPUT_BASE) && machine.count(0) == Long.MAX_VALUE,
                "Delete rejects a player out of range without changing stock");
        player.setPos(32.5, 80.5, .5); player.containerMenu = player.inventoryMenu;
        VerificationChecks.check(!menu.clickMenuButton(player, LootMenu.DELETE_OUTPUT_BASE), "Delete rejects an inactive machine menu");
        player.containerMenu = menu; player.setGameMode(GameType.SPECTATOR);
        VerificationChecks.check(!menu.clickMenuButton(player, LootMenu.DELETE_OUTPUT_BASE), "Spectators cannot delete machine loot");
        player.setGameMode(GameType.SURVIVAL);
        String memory = machine.memory.encode(); long revision = machine.outputs.revision();
        var area = new AABB(pos).inflate(3); int drops = level.getEntitiesOfClass(ItemEntity.class, area).size();
        VerificationChecks.check(menu.clickMenuButton(player, LootMenu.DELETE_OUTPUT_BASE) && machine.count(0) == 0 && machine.template(0).isEmpty()
                && menu.counts[0] == 0 && machine.outputs.revision() == revision + 1,
                "Delete clears the complete long maximum and synchronizes the empty output in one operation");
        VerificationChecks.check(machine.count(1) == 10 && machine.upgrades.getItem(0).is(upgrade) && player.getInventory().getItem(9).getCount() == 37
                && menu.getCarried().is(Items.APPLE) && menu.getCarried().getCount() == 3 && machine.memory.encode().equals(memory),
                "Delete preserves neighboring outputs, upgrades, player items, cursor items and paused generation state");
        VerificationChecks.check(level.getEntitiesOfClass(ItemEntity.class, area).size() == drops, "Deleted loot is not dropped into the world");
        VerificationChecks.check(!menu.clickMenuButton(player, LootMenu.DELETE_OUTPUT_BASE) && machine.outputs.revision() == revision + 1,
                "Deleting an empty slot has no effect");
        var copy = VerificationMod.roundTrip(machine);
        VerificationChecks.check(copy.count(0) == 0 && copy.count(1) == 10, "Deleted stock stays deleted after native persistence");
        machine.outputs.restore(35, new ItemStack(Items.STONE), 999);
        VerificationChecks.check(menu.clickMenuButton(player, LootMenu.DELETE_OUTPUT_BASE + 35) && machine.count(35) == 0,
                "The final output slot supports the same delete action");
        player.containerMenu = player.inventoryMenu;
        machine.outputs.clear(); machine.upgrades.clearContent(); level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }
}
