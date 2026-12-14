package net.gasharaujo.justgashloot.client;

import java.util.*;
import mezz.jei.api.*;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.IJeiRuntime;
import net.gasharaujo.justgashloot.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public final class LootJeiPlugin implements IModPlugin {
    private static final IRecipeType<LootCatalogPacket.Page> TYPE =
            IRecipeType.create("justgashloot", "loot_generator", LootCatalogPacket.Page.class);
    private final Set<LootCatalogPacket.Page> known = new LinkedHashSet<>();
    private List<LootCatalogPacket.Page> visible = List.of();

    @Override public Identifier getPluginUid() { return LootRuntime.id("justgashloot:loot_catalog"); }
    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new Category(registration.getJeiHelpers().getGuiHelper()));
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(TYPE, ModContent.BLOCK.get());
    }
    @Override public void registerRecipes(IRecipeRegistration registration) {
        visible = LootCatalogClient.current();
        registration.addRecipes(TYPE, visible);
        known.clear();
        known.addAll(visible);
    }
    @Override public void onRuntimeAvailable(IJeiRuntime runtime) {
        java.util.function.Consumer<List<LootCatalogPacket.Page>> refresh = pages -> {
            if (pages.equals(visible)) return;
            var manager = runtime.getRecipeManager();
            manager.hideRecipes(TYPE, visible);
            var newPages = pages.stream().filter(page -> !known.contains(page)).toList();
            manager.addRecipes(TYPE, newPages);
            known.addAll(newPages);
            manager.unhideRecipes(TYPE, pages);
            visible = pages;
        };
        LootCatalogClient.listen(refresh);
        refresh.accept(LootCatalogClient.current());
    }
    @Override public void onRuntimeUnavailable() { LootCatalogClient.listen(null); }

    private static final class Category implements IRecipeCategory<LootCatalogPacket.Page> {
        private final IDrawable icon;
        private final IDrawable slot;
        Category(IGuiHelper gui) {
            icon = gui.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModContent.BLOCK.get()));
            slot = gui.getSlotDrawable();
        }
        @Override public IRecipeType<LootCatalogPacket.Page> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.translatable("gui.justgashloot.jei.catalog"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 166; }
        @Override public int getHeight() { return 82; }

        @Override public void setRecipe(IRecipeLayoutBuilder builder, LootCatalogPacket.Page recipe, IFocusGroup focuses) {
            for (int i = 0; i < recipe.items().size(); i++) {
                ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(LootRuntime.id(recipe.items().get(i))));
                if (!stack.isEmpty()) builder.addSlot(RecipeIngredientRole.OUTPUT, 3 + i % 9 * 18, 26 + i / 9 * 18)
                        .setBackground(slot, -1, -1).addItemStack(stack);
            }
        }
        @Override public void draw(LootCatalogPacket.Page recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double x, double y) {
            var font = Minecraft.getInstance().font;
            graphics.text(font, font.plainSubstrByWidth(recipe.table(), 162), 2, 2, 0xFF404040, false);
            graphics.text(font, Component.translatable("gui.justgashloot.jei.outputs"), 2, 13, 0xFF404040, false);
        }
        @Override public void getTooltip(ITooltipBuilder tooltip, LootCatalogPacket.Page recipe, IRecipeSlotsView slots, double x, double y) {
            if (y < 13) tooltip.add(Component.literal(recipe.table()));
        }
    }
}
