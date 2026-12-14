package net.gasharaujo.justgashloot;

import java.util.*;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.vault.*;

public final class VerificationTrialScene {
    public static final BlockPos MACHINE = new BlockPos(20,81,1), FIRST = new BlockPos(19,81,1), SECOND = new BlockPos(21,81,1);
    public static void commands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("jglv3setup").executes(context -> {
            var player = context.getSource().getPlayerOrException(); var level = LootRuntime.level(player);
            level.getServer().setDifficulty(net.minecraft.world.Difficulty.PEACEFUL, true);
            player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            player.connection.teleport(20.5,81,4.5,180,15);
            for (int x=17;x<=23;x++) for(int z=-1;z<=6;z++) {
                level.setBlockAndUpdate(new BlockPos(x,80,z),Blocks.STONE.defaultBlockState());
                for(int y=81;y<85;y++) {
                    BlockPos p=new BlockPos(x,y,z);
                    if(level.getBlockEntity(p) instanceof LootEntity old) { old.outputs.clear(); old.upgrades.clearContent(); }
                    level.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
                }
            }
            level.setBlockAndUpdate(MACHINE,ModContent.TRIAL_BLOCK.get().defaultBlockState());
            level.setBlockAndUpdate(MACHINE.offset(-2,0,0),ModContent.TRIAL_BLOCK.get().defaultBlockState());
            var machine=(LootEntity)level.getBlockEntity(MACHINE); machine.energy=40000;
            for(var supplier:ModContent.ALL_ITEMS) if(supplier.get() instanceof UpgradeItem item && item.category==UpgradeItem.Category.ENERGY && item.tier==5)
                machine.upgrades.setItem(0,new ItemStack(item));
            for(var pos:List.of(FIRST,SECOND)) {
                level.setBlockAndUpdate(pos,Blocks.VAULT.defaultBlockState());
                ((VaultBlockEntity)level.getBlockEntity(pos)).setConfig(new VaultConfig(ResourceKey.create(Registries.LOOT_TABLE,LootRuntime.id(VerificationV2Checks.BASIC)),4,4.5,new ItemStack(Items.TRIAL_KEY),Optional.empty()));
            }
            LibraryData.get(level.getServer()).book.players.remove(player.getUUID().toString());
            var d=GenerationBalance.DEFAULT;
            GenerationBalance.current=new GenerationBalance(400,800,2,d.intervals,d.lavaTicks,new int[]{40,200,100,60,20,4},d.rolls,d.luck);
            player.getInventory().clearContent(); player.getInventory().setItem(9,new ItemStack(Items.TRIAL_KEY,64));
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(ModContent.ALL_ITEMS.stream().map(java.util.function.Supplier::get).filter(item->item instanceof TabletItem).findFirst().orElseThrow()));
            Tablets.sync(player,false,"",0); return 1;
        }));
        dispatcher.register(Commands.literal("jglv3open").executes(context -> {
            var player=context.getSource().getPlayerOrException();
            Platform.open(player,(LootEntity)LootRuntime.level(player).getBlockEntity(MACHINE));return 1;
        }));
        dispatcher.register(Commands.literal("jglv3assert").executes(context -> {
            var player=context.getSource().getPlayerOrException(); var level=LootRuntime.level(player); var machine=(LootEntity)level.getBlockEntity(MACHINE);
            boolean passed=machine.isTrial() && machine.tableId().equals(VerificationV2Checks.BASIC) && machine.upgrades.getItem(4).getCount()<64
                    && machine.upgrades.getItem(4).getCount()>0 && machine.count(0)>0 && machine.memory.owner==null && !machine.paused()
                    && machine.getBlockState().getValue(TrialBlock.OPERATING);
            try { java.nio.file.Files.writeString(java.nio.file.Path.of("trial-ui-server-results.json"),"{\"passed\":"+passed+",\"keysRemaining\":"+machine.upgrades.getItem(4).getCount()+",\"diamonds\":"+machine.count(0)+"}\n"); }
            catch(java.io.IOException e){throw new RuntimeException(e);} return passed?1:0;
        }));
    }
}
