package net.gasharaujo.justgashloot;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.crafting.*;
import net.neoforged.neoforge.registries.*;

record MaterialsIngredient() implements ICustomIngredient {
    static final java.util.function.Supplier<IngredientType<MaterialsIngredient>> TYPE =
            EnchantedIngredient.TYPES.register("generator_material", () -> new IngredientType<>(
                    com.mojang.serialization.MapCodec.unit(new MaterialsIngredient())));
    @Override public boolean test(ItemStack stack) { return GeneratorMaterials.matches(stack); }
    @Override public java.util.stream.Stream<net.minecraft.core.Holder<Item>> items() {
        return GeneratorMaterials.items().map(Item::builtInRegistryHolder).map(holder -> holder);
    }
    @Override public boolean isSimple() { return false; }
    @Override public IngredientType<?> getType() { return TYPE.get(); }
}
