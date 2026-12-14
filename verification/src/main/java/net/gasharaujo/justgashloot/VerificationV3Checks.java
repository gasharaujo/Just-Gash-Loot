package net.gasharaujo.justgashloot;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.vault.*;

/** Real block, menu, vault, crafting, configuration and persistence checks for 3.0. */
public final class VerificationV3Checks {
    private static final BlockPos POS = new BlockPos(20, 80, 0);
    private static final String NORMAL = "minecraft:chests/trial_chambers/reward", OMINOUS = NORMAL + "_ominous";
    private static void check(boolean value, String text) { VerificationChecks.check(value, text); }
    private static Item upgrade(UpgradeItem.Category category, int tier) {
        return ModContent.ALL_ITEMS.stream().map(java.util.function.Supplier::get)
                .filter(item -> item instanceof UpgradeItem u && u.category == category && u.tier == tier).findFirst().orElseThrow();
    }
    public static LootEntity fresh(ServerLevel level) {
        if (level.getBlockEntity(POS) instanceof LootEntity old) { old.outputs.clear(); old.upgrades.clearContent(); }
        level.setBlockAndUpdate(POS, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(POS, ModContent.TRIAL_BLOCK.get().defaultBlockState());
        var machine = (LootEntity) level.getBlockEntity(POS);
        machine.setTable(VerificationV2Checks.BASIC);
        machine.upgrades.setItem(0, new ItemStack(upgrade(UpgradeItem.Category.SPEED, 5)));
        return machine;
    }
    private static void cycle(LootEntity machine) { for (int i = 0; i < 4; i++) { machine.energy = 40000; machine.serverTick(); } }
    public static void run(MinecraftServer server) {
        ServerLevel level = server.overworld();
        check(ModConfiguration.ENERGY.get() == GenerationBalance.current.energyPerCycle && ModConfiguration.CAPTURES.get() == 1,
                "Native server config is loaded with compatible defaults");
        check(TrialKeys.accepts(new ItemStack(Items.TRIAL_KEY)) && TrialKeys.accepts(new ItemStack(Items.OMINOUS_TRIAL_KEY)), "Both vanilla Trial Keys are accepted without integration mods");
        LootEntity machine = fresh(level);
        check(machine != null && machine.isTrial() && !machine.getBlockState().getValue(TrialBlock.OPERATING), "Trial Simulator creates its entity in the grey idle state");
        machine.energy = 40000; machine.serverTick();
        check(machine.energy == 40000 && machine.memory.cycle.work == 0, "Missing key prevents fuel use and progress");
        var player = VerificationMod.player(level, "JglV3Tester"); player.setPos(20.5, 80.5, .5); player.getInventory().clearContent();
        var menu = new LootMenu(303, player.getInventory(), machine); player.containerMenu = menu;
        check(menu.trial && menu.getType() == ModContent.TRIAL_MENU.get(), "Simulator menu type tells the client which fifth-slot rules to use");
        check(menu.getSlot(40).mayPlace(new ItemStack(Items.TRIAL_KEY)) && menu.getSlot(40).getMaxStackSize() == 64
                && !menu.getSlot(40).mayPlace(new ItemStack(upgrade(UpgradeItem.Category.PLAYER, 0))), "Key input accepts a stack and rejects Player Upgrade");
        check(!menu.getSlot(36).mayPlace(new ItemStack(Items.TRIAL_KEY)), "Keys cannot enter general upgrade slots");
        player.getInventory().setItem(9, new ItemStack(Items.TRIAL_KEY, 64)); menu.quickMoveStack(player, 41);
        check(machine.upgrades.getItem(4).getCount() == 64 && player.getInventory().getItem(9).isEmpty() && machine.memory.owner == null, "Shift-click transfers all keys without binding a Player Upgrade owner");
        machine.energy = 40000; machine.serverTick();
        check(machine.getBlockState().getValue(TrialBlock.OPERATING) && machine.upgrades.getItem(4).getCount() == 64, "Working simulator turns blue without consuming a key before completion");
        var restored = VerificationMod.roundTrip(machine); restored.setLevel(level);
        check(restored.isTrial() && restored.upgrades.getItem(4).getCount() == 64 && restored.memory.cycle.work == 600, "Native save preserves simulator type, key stack and partial progress");
        machine.setPaused(true); int before = machine.energy; int work = machine.memory.cycle.work; machine.serverTick();
        check(!machine.getBlockState().getValue(TrialBlock.OPERATING) && machine.energy == before && machine.memory.cycle.work == work, "Pause immediately greys the simulator and preserves fuel, keys and progress");
        machine.setPaused(false); for (int i = 0; i < 3; i++) { machine.energy = 40000; machine.serverTick(); }
        check(machine.upgrades.getItem(4).getCount() == 63 && machine.count(0) == 2, "Completed cycle consumes exactly one key and stores the loot");
        machine = fresh(level); machine.upgrades.setItem(4, new ItemStack(Items.TRIAL_KEY, 2));
        machine.upgrades.setItem(1, new ItemStack(upgrade(UpgradeItem.Category.QUANTITY, 5))); cycle(machine);
        check(machine.count(0) == 16 && machine.upgrades.getItem(4).getCount() == 1, "Quantity keeps generator rules: eight rolls share one cycle and one key");
        machine.upgrades.removeItem(4, 1); before = machine.energy; machine.serverTick();
        check(machine.energy == before && !machine.getBlockState().getValue(TrialBlock.OPERATING), "Removing the last key greys the block without another fuel charge");
        machine = fresh(level); machine.upgrades.setItem(4, new ItemStack(Items.TRIAL_KEY)); machine.setTable(OMINOUS); machine.energy = 40000; machine.serverTick();
        check(machine.energy == 40000 && machine.upgrades.getItem(4).getCount() == 1, "Ominous vault reward rejects a normal key before spending resources");
        machine.upgrades.setItem(4, new ItemStack(Items.OMINOUS_TRIAL_KEY)); cycle(machine);
        check(machine.upgrades.getItem(4).isEmpty() && java.util.stream.IntStream.range(0,36).anyMatch(i -> machineCount(level, i) > 0), "Real ominous vault table rolls successfully using its matching key");
        machine = fresh(level); machine.setTable(NORMAL); machine.upgrades.setItem(4, new ItemStack(Items.TRIAL_KEY)); cycle(machine);
        check(machine.upgrades.getItem(4).isEmpty() && java.util.stream.IntStream.range(0,36).anyMatch(i -> machineCount(level, i) > 0), "Real normal vault table rolls successfully using a normal key");
        machine = fresh(level); machine.setTable("justgashloot:removed/table"); machine.upgrades.setItem(4, new ItemStack(Items.TRIAL_KEY, 8)); machine.energy = 40000; machine.serverTick();
        check(machine.energy == 40000 && machine.upgrades.getItem(4).getCount() == 8, "Unavailable loot table consumes neither keys nor fuel");
        machine = fresh(level); machine.upgrades.setItem(4, new ItemStack(Items.TRIAL_KEY)); machine.serverTick();
        check(!machine.getBlockState().getValue(TrialBlock.OPERATING), "Fuel starvation keeps the simulator grey");
        machine.setVoidRules(List.of("minecraft:diamond")); cycle(machine);
        check(machine.count(0) == 0 && machine.upgrades.getItem(4).isEmpty(), "Simulator shares Void Filter behavior and still charges the completed cycle key");
        VerificationV3Platform.recipes(level, player);
        learning(level, player);
        machine = fresh(level); machine.upgrades.setItem(4, new ItemStack(Items.TRIAL_KEY, 64)); machine.setTable(VerificationV2Checks.BASIC, "minecraft:trial_key", 2);
        restored = VerificationMod.roundTrip(machine);
        check(restored.upgrades.getItem(4).getCount() == 64 && restored.memory.keyCount == 2 && restored.memory.key.equals("minecraft:trial_key"), "Captured key requirement and its amount survive native persistence");
        cycle(machine); check(machine.upgrades.getItem(4).getCount() == 62, "Custom vault key count is charged exactly once per cycle");
        machine.outputs.clear(); machine.upgrades.clearContent(); level.setBlockAndUpdate(POS, Blocks.AIR.defaultBlockState()); player.containerMenu = player.inventoryMenu;
    }
    private static long machineCount(ServerLevel level, int slot) { return ((LootEntity)level.getBlockEntity(POS)).count(slot); }
    private static void learning(ServerLevel level, ServerPlayer player) {
        var d = GenerationBalance.DEFAULT;
        GenerationBalance.current = new GenerationBalance(d.energyPerCycle, d.lavaPerCycle, 2, d.intervals, d.lavaTicks, d.feTicks, d.rolls, d.luck);
        try {
            var data = LibraryData.get(level.getServer()); data.book.players.remove(player.getUUID().toString());
            BlockPos a = POS.offset(2,0,0), b = POS.offset(3,0,0);
            level.setBlockAndUpdate(a, Blocks.VAULT.defaultBlockState()); level.setBlockAndUpdate(b, Blocks.VAULT.defaultBlockState());
            var first = (VaultBlockEntity) level.getBlockEntity(a); var second = (VaultBlockEntity) level.getBlockEntity(b);
            check(NORMAL.equals(LootRuntime.capture(first)), "Tablet reads the vault reward table rather than its display table");
            Tablets.capture(player, first);
            check(!Tablets.library(player).tables().contains(NORMAL) && Tablets.library(player).sources.get(NORMAL).size() == 1, "First distinct source stores learning progress without unlocking or selecting the table");
            Tablets.capture(player, first);
            check(Tablets.library(player).sources.get(NORMAL).size() == 1, "Repeated clicks on the same vault cannot advance learning");
            var encoded = LibraryBook.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, data.book).result().orElseThrow();
            data.book = LibraryBook.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, encoded).result().orElseThrow();
            Tablets.capture(player, first);
            check(Tablets.library(player).sources.get(NORMAL).size() == 1, "Persisted source identities still prevent duplicate learning after reload");
            Tablets.capture(player, second);
            check(Tablets.library(player).active().equals(NORMAL) && Tablets.library(player).tables().contains(NORMAL)
                    && !Tablets.library(player).sources.containsKey(NORMAL), "Second distinct vault unlocks and selects the shared personal table");
            var decoded = LibraryBook.decode(data.book.encode()).player(player.getUUID());
            check(decoded.key(NORMAL).equals("minecraft:trial_key"), "Vault key metadata survives both supported library storage formats");
            var generator = new LootEntity(POS, ModContent.BLOCK.get().defaultBlockState()); generator.setLevel(level); Tablets.configure(player, generator);
            check(generator.tableId().isEmpty(), "Vault tables cannot bypass key consumption through the Loot Generator");
            var simulator = fresh(level); Tablets.configure(player, simulator);
            check(simulator.tableId().equals(NORMAL) && simulator.memory.key.equals("minecraft:trial_key"), "Tablet applies the learned vault table and its key requirement to the simulator");
            second.setConfig(new VaultConfig(ResourceKey.create(Registries.LOOT_TABLE, LootRuntime.id(OMINOUS)), 4, 4.5, new ItemStack(Items.OMINOUS_TRIAL_KEY), Optional.empty()));
            check(OMINOUS.equals(LootRuntime.capture(second)), "Ominous capture reads its configured reward table");
            level.setBlockAndUpdate(a, Blocks.AIR.defaultBlockState()); level.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
        } finally { GenerationBalance.current = d; }
    }
}
