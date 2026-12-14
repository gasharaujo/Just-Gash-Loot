package net.gasharaujo.justgashloot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;

/** Enumerates declared entries without rolling a table, running functions or advancing its RNG. */
public final class LootContents {
    private static final Map<LootTable, Set<ItemStack>> CACHE = new WeakHashMap<>();

    static Set<ItemStack> items(ServerLevel level, LootTable table) {
        return CACHE.computeIfAbsent(table, key -> {
            Set<String> ids = new TreeSet<>();
            collect(level, LootRuntime.encode(level, key), ids, new HashSet<>());
            Set<ItemStack> result = new LinkedHashSet<>();
            for (String id : ids) {
                var item = LootRuntime.lootItem(id);
                if (item != net.minecraft.world.item.Items.AIR && item != ModContent.CORE.get()) result.add(new ItemStack(item));
            }
            return Collections.unmodifiableSet(result);
        });
    }

    private static String field(JsonObject object, String name) {
        JsonElement value = object.get(name);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() ? value.getAsString() : "";
    }

    private static void collect(ServerLevel level, JsonElement element, Set<String> items, Set<String> visited) {
        if (element == null) return;
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) collect(level, child, items, visited);
            return;
        }
        if (!element.isJsonObject()) return;
        JsonObject object = element.getAsJsonObject();
        String type = field(object, "type").replaceFirst("^minecraft:", "");
        String name = field(object, "name");
        switch (type) {
            case "item" -> {
                String id = VoidRules.normalize(name);
                if (!id.isEmpty() && !id.startsWith("#")) items.add(id);
            }
            case "tag" -> {
                if (LootRuntime.validId(name)) {
                    var tag = TagKey.create(Registries.ITEM, LootRuntime.id(name));
                    LootRuntime.tagItems(tag).forEach(item -> items.add(BuiltInRegistries.ITEM.getKey(item).toString()));
                }
            }
            case "loot_table" -> {
                JsonElement target = object.has("value") ? object.get("value") : object.get("name");
                if (target != null && target.isJsonObject()) collect(level, target, items, visited);
                else {
                    String id = field(object, object.has("value") ? "value" : "name");
                    if (LootRuntime.validId(id) && visited.add(id)) {
                        LootTable table = LootRuntime.resolve(level, id);
                        if (table != null) collect(level, LootRuntime.encode(level, table), items, visited);
                    }
                }
            }
            default -> { }
        }
        for (String key : List.of("pools", "entries", "children"))
            collect(level, object.get(key), items, visited);
    }

    public static Map<String, List<String>> catalog(ServerLevel level) {
        Map<String, List<String>> result = new TreeMap<>();
        for (String id : LootRuntime.tables(level)) {
            LootTable table = LootRuntime.resolve(level, id);
            if (table == null || !LootRuntime.generatorTable(id, table)) continue;
            var items = items(level, table).stream().map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()).toList();
            if (!items.isEmpty()) result.put(id, items);
        }
        return result;
    }

    static void invalidate() { CACHE.clear(); }
}
