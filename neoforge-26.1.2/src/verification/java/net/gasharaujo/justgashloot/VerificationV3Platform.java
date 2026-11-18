package net.gasharaujo.justgashloot;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
final class VerificationV3Platform {
    static void recipes(ServerLevel level, ServerPlayer player) {
        ShapedRecipe recipe = (ShapedRecipe) level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, LootRuntime.id("justgashloot:trial_simulator"))).orElseThrow().value();
        for (Item left : List.of(Items.TRIAL_KEY, Items.OMINOUS_TRIAL_KEY)) for (Item right : List.of(Items.TRIAL_KEY, Items.OMINOUS_TRIAL_KEY)) {
            var items = new ArrayList<ItemStack>(Collections.nCopies(9, ItemStack.EMPTY));
            items.set(3, new ItemStack(left)); items.set(4, new ItemStack(ModContent.BLOCK.get())); items.set(5, new ItemStack(right));
            var input = CraftingInput.of(3,3,items);
            VerificationChecks.check(recipe.matches(input, level) && recipe.assemble(input).is(ModContent.TRIAL_BLOCK.get().asItem()), "KLK crafting accepts normal, ominous or mixed keys in any crafting row");
            player.getInventory().clearContent();
            var menu = new net.minecraft.world.inventory.CraftingMenu(304, player.getInventory(), net.minecraft.world.inventory.ContainerLevelAccess.create(level, player.blockPosition()));
            player.containerMenu = menu;
            for (int i=0;i<9;i++) menu.getSlot(i+1).set(items.get(i).copy());
            menu.quickMoveStack(player,0);
            VerificationChecks.check(java.util.stream.IntStream.range(1,10).allMatch(i -> menu.getSlot(i).getItem().isEmpty())
                    && player.getInventory().contains(new ItemStack(ModContent.TRIAL_BLOCK.get())), "Actual simulator crafting consumes both keys and generator and gives one simulator");
        }
        var wrong = new ArrayList<ItemStack>(List.of(new ItemStack(Items.IRON_INGOT), new ItemStack(ModContent.BLOCK.get()), new ItemStack(Items.TRIAL_KEY)));
        VerificationChecks.check(!recipe.matches(CraftingInput.of(3,1,wrong),level), "Simulator crafting rejects unrelated key substitutes");
        player.containerMenu=player.inventoryMenu;
    }
}
