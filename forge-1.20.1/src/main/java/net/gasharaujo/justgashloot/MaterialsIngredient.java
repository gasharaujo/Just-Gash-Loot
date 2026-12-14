package net.gasharaujo.justgashloot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.*;
import com.google.gson.*;
import net.minecraft.network.FriendlyByteBuf;

final class MaterialsIngredient extends AbstractIngredient {
    MaterialsIngredient() { super(java.util.stream.Stream.empty()); }
    @Override public boolean test(ItemStack stack) { return GeneratorMaterials.matches(stack); }
    @Override public boolean isSimple() { return false; }
    @Override public boolean isEmpty() { return false; }
    @Override public ItemStack[] getItems() { return GeneratorMaterials.items().map(ItemStack::new).toArray(ItemStack[]::new); }
    @Override public IIngredientSerializer<? extends Ingredient> getSerializer() { return SERIALIZER; }
    @Override public JsonElement toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", "justgashloot:generator_material");
        return json;
    }
    static final IIngredientSerializer<MaterialsIngredient> SERIALIZER = new IIngredientSerializer<>() {
        public MaterialsIngredient parse(JsonObject json) { return new MaterialsIngredient(); }
        public MaterialsIngredient parse(FriendlyByteBuf buffer) { return new MaterialsIngredient(); }
        public void write(FriendlyByteBuf buffer, MaterialsIngredient value) {}
    };
}
