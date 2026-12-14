package net.gasharaujo.justgashloot;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

final class VerificationBalance {
    private static void check(boolean condition, String message) { VerificationChecks.check(condition, message); }
    static void run(ServerLevel level) {
        LootPolicy defaults = LootPolicy.current;
        var diamond = new ItemStack(Items.DIAMOND, 5);
        check(defaults.multiplier(diamond) == 0.5 && LootEntity.liquidFuel() == Fluids.LAVA, "Native config defaults to half loot and lava fuel");
        var policy = new LootPolicy(0.5, "water",
                List.of("minecraft:enchanted_book", "minecraft:diamond_sword", "#minecraft:planks"),
                List.of("minecraft:oak_planks"), List.of("minecraft:looting=3"),
                List.of("#minecraft:planks=2", "minecraft:oak_planks=0", "minecraft:diamond=0.5"));
        check(policy.multiplier(diamond) == 0.25 && policy.multiplier(new ItemStack(Items.OAK_PLANKS)) == 0
                && policy.multiplier(new ItemStack(Items.BIRCH_PLANKS)) == 1, "Base loot multiplies configured rates and exact item rules override tags");
        var random = RandomSource.create(310);
        int kept = 0;
        for (int i = 0; i < 20_000; i++) {
            long result = policy.scaledAmount(diamond, random);
            if (result == 5) kept++;
            else if (result != 0) throw new AssertionError("Fractional rate split a loot stack");
        }
        check(kept > 4700 && kept < 5300, "Fractional loot multipliers keep entire stacks at the configured probability");

        var pos = new BlockPos(32, 80, 0);
        level.setBlockAndUpdate(pos, ModContent.BLOCK.get().defaultBlockState());
        var machine = (LootEntity) level.getBlockEntity(pos);
        var player = VerificationMod.player(level, "JglBalance");
        var hand = InteractionHand.MAIN_HAND;
        machine.lava = 1000;
        LootPolicy.current = policy;
        try {
            check(machine.storedLiquid() == Fluids.LAVA && !machine.acceptsLiquid(Fluids.WATER), "Fuel changes preserve old lava without mixing it with the new fuel");
            player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            Interactions.use(level, pos, player, hand);
            check(machine.lava == 0 && player.getItemInHand(hand).is(Items.LAVA_BUCKET), "An empty bucket retrieves the actual stored fluid after a fuel change");
            player.setItemInHand(hand, new ItemStack(Items.WATER_BUCKET));
            Interactions.use(level, pos, player, hand);
            check(machine.lava == 1000 && machine.storedLiquid() == Fluids.WATER && player.getItemInHand(hand).is(Items.BUCKET)
                    && VerificationMod.roundTrip(machine).storedLiquid() == Fluids.WATER, "Configured water bucket fills the machine and the fluid identity persists");
            machine.setTable(VerificationV2Checks.BASIC);
            machine.serverTick();
            check(machine.lava == 999 && machine.memory.cycle.advanced, "Alternative liquid powers generation");

            var lootingBook = VerificationV2Platform.enchanted(level, false, true, 3);
            var lootingSword = VerificationV2Platform.enchanted(level, false, false, 3);
            var lowerBook = VerificationV2Platform.enchanted(level, false, true, 2);
            machine.setVoidRules(List.of("minecraft:diamond_sword"));
            check(!policy.discards(lootingBook, machine.voidRules()) && !policy.discards(lootingSword, machine.voidRules())
                    && policy.discards(lowerBook, machine.voidRules()) && policy.discards(new ItemStack(Items.DIAMOND_SWORD), machine.voidRules()),
                    "Exact enchantment whitelist exempts stored books and applied tools from both blacklists");
            check(!policy.discards(new ItemStack(Items.OAK_PLANKS), machine.voidRules())
                    && policy.discards(new ItemStack(Items.BIRCH_PLANKS), machine.voidRules()) && !policy.discards(diamond, machine.voidRules()),
                    "Item whitelist overrides tag blacklist and other items stay eligible");
            machine.addGeneratedLoot(lowerBook, 1);
            machine.addGeneratedLoot(lootingBook, 1);
            check(machine.count(0) == 1 && Platform.sameItem(machine.template(0), lootingBook), "Real generated insertion applies whitelist before storage");
        } finally {
            LootPolicy.current = defaults;
            machine.outputs.clear();
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }
}
