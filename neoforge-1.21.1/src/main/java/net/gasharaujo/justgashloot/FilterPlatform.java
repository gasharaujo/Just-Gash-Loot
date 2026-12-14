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
        var tags = BuiltInRegistries.ITEM.getTagNames().map(tag -> "#" + tag.location());
        var values = text.startsWith("#") ? tags : java.util.stream.Stream.concat(
                BuiltInRegistries.ITEM.keySet().stream().map(Object::toString), tags);
        return values.filter(value -> VoidRules.matchesSearch(value, text)).sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())).limit(8).toList();
    }
    public static boolean exists(String rule) {
        return rule.startsWith("#") ? net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagNames().anyMatch(tag -> ("#" + tag.location()).equals(rule))
                : BuiltInRegistries.ITEM.containsKey(LootRuntime.id(rule));
    }
}
