package net.gasharaujo.justgashloot;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

final class GeneratorRecipe extends ShapedRecipe {
    private static final Ingredient IRON = Ingredient.of(Items.IRON_INGOT);
    private static final Ingredient CHEST = Ingredient.of(Items.CHEST);
    private static final Ingredient MATERIAL = new MaterialsIngredient();
    private static Ingredient tablet() { return Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(LootRuntime.id("justgashloot:loot_tablet"))); }

    GeneratorRecipe(net.minecraft.resources.ResourceLocation id) {
        super(id, "", CraftingBookCategory.MISC, 3, 3, NonNullList.of(Ingredient.EMPTY,
                IRON, MATERIAL, IRON, CHEST, tablet(), CHEST, IRON, MATERIAL, IRON), new ItemStack(ModContent.BLOCK.get()));
    }

    @Override public NonNullList<ItemStack> getRemainingItems(net.minecraft.world.inventory.CraftingContainer input) {
        var remaining = super.getRemainingItems(input);
        for (int slot = 0; slot < input.getContainerSize(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (Tablets.isTablet(stack)) remaining.set(slot, stack.copyWithCount(1));
        }
        return remaining;
    }

    @Override public RecipeSerializer<?> getSerializer() { return ModContent.GENERATOR_RECIPE.get(); }

    static final class Serializer implements RecipeSerializer<GeneratorRecipe> {
        @Override public GeneratorRecipe fromJson(net.minecraft.resources.ResourceLocation id, com.google.gson.JsonObject json) { return new GeneratorRecipe(id); }
        @Override public GeneratorRecipe fromNetwork(net.minecraft.resources.ResourceLocation id, net.minecraft.network.FriendlyByteBuf buffer) { return new GeneratorRecipe(id); }
        @Override public void toNetwork(net.minecraft.network.FriendlyByteBuf buffer, GeneratorRecipe recipe) {}
    }
}
