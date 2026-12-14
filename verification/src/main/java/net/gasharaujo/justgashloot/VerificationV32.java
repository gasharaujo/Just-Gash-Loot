package net.gasharaujo.justgashloot;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

final class VerificationV32 {
    private static void check(boolean condition, String message) { VerificationChecks.check(condition, message); }

    static void run(ServerLevel level) {
        var catalog = LootContents.catalog(level);
        check(catalog.getOrDefault("justgashloot:chests/core_test", List.of()).equals(List.of("minecraft:diamond")),
                "JEI catalog finds nested table items and omits Loot Core");
        var contents = LootContents.items(level, LootRuntime.resolve(level, "justgashloot:chests/core_test"));
        var sum = new ConsumptionRules(false, List.of(
                "item minecraft:diamond multiplier=1.2",
                "table justgashloot:chests/core_test multiplier=2"));
        check(sum.cost("justgashloot:chests/core_test", contents, 100000) == 320000,
                "Production prices add matching entry and table multipliers");
        var totals = new ConsumptionRules(false, List.of("item minecraft:diamond multiplier=2",
                "table justgashloot:chests/core_test total=350k", "item minecraft:diamond total=0.3m"));
        check(totals.cost("justgashloot:chests/core_test", contents, 100000) == 350000,
                "Fixed total wins over multipliers and accepts compact numbers");

        var pos = new BlockPos(9, 80, 0);
        level.setBlockAndUpdate(pos, ModContent.BLOCK.get().defaultBlockState());
        var machine = (LootEntity) level.getBlockEntity(pos);
        machine.setVoidRules(List.of("#minecraft:planks", "minecraft:enchanted_book"));
        machine.setVoidAllowed(List.of("minecraft:oak_planks", "@minecraft:looting=2"));
        machine = VerificationMod.roundTrip(machine);
        check(machine.voidAllowed().size() == 2, "Machine allowlist survives native save and reload");
        check(machine.addGeneratedLoot(new ItemStack(Items.OAK_PLANKS), 1) == 0
                        && machine.template(0).is(Items.OAK_PLANKS)
                        && machine.addGeneratedLoot(new ItemStack(Items.BIRCH_PLANKS), 1) == 0
                        && machine.count(0) == 1,
                "Local item allowlist overrides the machine tag blacklist");
        var book = VerificationV2Platform.enchanted(level, false, true, 3);
        machine.addGeneratedLoot(book, 1);
        check(Platform.sameItem(machine.template(1), book), "A level III enchantment passes a minimum level II allowlist");
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());

        var player = VerificationV32Platform.chestPlayer(level);
        int cores = 0;
        for (int i = 0; i < 50; i++) {
            cores += VerificationV32Platform.openChest(level, pos, player);
            if (i < 49 && cores != 0) throw new AssertionError("Early Loot Core");
        }
        check(cores == 1, "Exactly one Loot Core after 50 real chest fills");
        VerificationV32Platform.recipe(level);
    }
}
