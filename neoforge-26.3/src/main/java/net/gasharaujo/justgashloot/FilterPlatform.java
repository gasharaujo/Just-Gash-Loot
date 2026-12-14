package net.gasharaujo.justgashloot;
import java.util.*;
import net.minecraft.core.registries.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
public final class FilterPlatform {
    private FilterPlatform() {}
    public static boolean matches(ItemStack stack, List<String> rules) {
        String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        for (String rule : rules) {
            if (rule.startsWith("#")) { if (matchesTag(stack, rule)) return true; }
            else if (rule.equals(item)) return true;
        }
        return false;
    }
    static boolean matchesTag(ItemStack stack, String rule) {
        return stack.is(TagKey.create(Registries.ITEM, LootRuntime.id(rule.substring(1))));
    }
    public static List<String> suggestions(String query) {
        String text = query.strip().toLowerCase(Locale.ROOT);
        var tags = BuiltInRegistries.ITEM.listTagIds().map(tag -> "#" + tag.location());
        var values = text.startsWith("#") ? tags : java.util.stream.Stream.concat(
                BuiltInRegistries.ITEM.keySet().stream().map(Object::toString), tags);
        return values.filter(value -> VoidRules.matchesSearch(value, text)).sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())).limit(8).toList();
    }
    static List<String> suggestions(net.minecraft.server.level.ServerPlayer player, String query, boolean allowed) {
        if (!allowed || !query.strip().startsWith("@")) return suggestions(query);
        String[] parts = query.strip().substring(1).split("=", 2);
        String suffix = parts.length > 1 ? "=" + parts[1] : "";
        return enchantments(player).filter(id -> VoidRules.matchesSearch(id, parts[0]))
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .map(id -> "@" + id + suffix).filter(id -> id.length() <= VoidRules.LENGTH).limit(8).toList();
    }
    static boolean exists(net.minecraft.server.level.ServerPlayer player, String rule) {
        if (!rule.startsWith("@")) return exists(rule);
        String id = VoidRules.EnchantmentRule.parse(rule.substring(1)).id();
        return enchantments(player).anyMatch(id::equals);
    }
    private static java.util.stream.Stream<String> enchantments(net.minecraft.server.level.ServerPlayer player) {
        return LootRuntime.level(player).registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElementIds().map(key -> key.identifier().toString());
    }
    public static boolean exists(String rule) {
        return rule.startsWith("#") ? net.minecraft.core.registries.BuiltInRegistries.ITEM.listTagIds().anyMatch(tag -> ("#" + tag.location()).equals(rule))
                : BuiltInRegistries.ITEM.containsKey(LootRuntime.id(rule));
    }
}
