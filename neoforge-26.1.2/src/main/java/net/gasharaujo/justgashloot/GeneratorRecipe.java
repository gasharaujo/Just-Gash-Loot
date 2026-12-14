package net.gasharaujo.justgashloot;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

final class GeneratorRecipe extends ShapedRecipe {
    private static final Ingredient IRON = Ingredient.of(Items.IRON_INGOT);
    private static final Ingredient CHEST = Ingredient.of(Items.CHEST);
    private static final Ingredient MATERIAL = new MaterialsIngredient().toVanilla();
    private static Ingredient tablet() { return Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(LootRuntime.id("justgashloot:loot_tablet"))); }

    GeneratorRecipe() {
        super(new Recipe.CommonInfo(true), new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
                pattern(), new ItemStackTemplate(ModContent.BLOCK.get().asItem()));
    }
    private static ShapedRecipePattern pattern() {
        return ShapedRecipePattern.of(java.util.Map.of('f', IRON, 'r', MATERIAL, 'b', CHEST, 't', tablet()),
                "frf", "btb", "frf");
    }

    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = super.getRemainingItems(input);
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (Tablets.isTablet(stack)) remaining.set(slot, stack.copyWithCount(1));
        }
        return remaining;
    }

    @Override public RecipeSerializer<ShapedRecipe> getSerializer() { return ModContent.GENERATOR_RECIPE.get(); }

    static RecipeSerializer<ShapedRecipe> serializer() {
        return new RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(GeneratorRecipe::new),
                net.minecraft.network.codec.StreamCodec.of((buffer, recipe) -> {}, buffer -> new GeneratorRecipe()));
    }
}
