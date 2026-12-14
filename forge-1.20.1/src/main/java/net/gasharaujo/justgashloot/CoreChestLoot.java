package net.gasharaujo.justgashloot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.registries.*;

final class CoreChestLoot extends LootModifier {
    static final Codec<CoreChestLoot> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, CoreChestLoot::new));
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "justgashloot");

    static {
        MODIFIERS.register("core_chest_loot", () -> CODEC);
    }

    private CoreChestLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    static void register(net.minecraftforge.eventbus.api.IEventBus bus) { MODIFIERS.register(bus); }
    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }

    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!(context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof ServerPlayer player) || player instanceof FakePlayer)
            return loot;
        var origin = context.getParamOrNull(LootContextParams.ORIGIN);
        var id = context.getQueriedLootTableId();
        if (origin == null || id == null) return loot;
        var level = context.getLevel();
        if (!(level.getBlockState(BlockPos.containing(origin)).getBlock() instanceof ChestBlock)) return loot;

        var table = LootRuntime.resolve(level, id.toString());
        if (table == null || !LootRuntime.generatorTable(id.toString(), table)) return loot;
        var library = LibraryData.get(level.getServer());
        boolean reward = library.book.player(player.getUUID()).openedChest();
        library.setDirty();
        if (reward) loot.add(new ItemStack(ModContent.CORE.get()));
        return loot;
    }
}
