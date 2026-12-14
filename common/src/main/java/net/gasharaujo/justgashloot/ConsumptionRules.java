package net.gasharaujo.justgashloot;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.world.item.ItemStack;

final class ConsumptionRules {
    static final List<String> DEFAULT = List.of(
            "item minecraft:diamond multiplier=1.2",
            "item minecraft:netherite_ingot multiplier=2",
            "tag minecraft:storage_blocks multiplier=1.5",
            "table minecraft:chests/bastion_treasure total=350k");
    private static final Pattern NUMBER = Pattern.compile("[0-9]+(?:\\.[0-9]+)?[kmb]?");
    static volatile ConsumptionRules current = new ConsumptionRules(false, DEFAULT);
    private final boolean legacy;
    private final List<Rule> rules;

    ConsumptionRules(boolean legacy, List<? extends String> entries) {
        this.legacy = legacy;
        rules = entries.stream().map(Rule::parse).toList();
    }

    double cost(String table, Set<ItemStack> items, double base) {
        if (legacy) return base;
        double sum = 0;
        double total = -1;
        boolean multiplied = false;
        for (Rule rule : rules) {
            boolean matches = switch (rule.type) {
                case "table" -> rule.id.equals(table);
                case "item" -> items.stream().anyMatch(stack -> FilterPlatform.matches(stack, List.of(rule.id)));
                case "tag" -> items.stream().anyMatch(stack -> FilterPlatform.matchesTag(stack, "#" + rule.id));
                default -> false;
            };
            if (!matches) continue;
            if (rule.total) total = Math.max(total, rule.amount);
            else { sum += rule.amount; multiplied = true; }
        }
        return total >= 0 ? total : Math.min(Integer.MAX_VALUE, multiplied ? base * sum : base);
    }

    static boolean valid(Object value) {
        if (!(value instanceof String text)) return false;
        try { Rule.parse(text); return true; }
        catch (IllegalArgumentException invalid) { return false; }
    }

    private record Rule(String type, String id, boolean total, double amount) {
        static Rule parse(String text) {
            String[] parts = text.strip().toLowerCase(Locale.ROOT).split("\\s+");
            if (parts.length != 3 || !List.of("item", "tag", "table").contains(parts[0]))
                throw new IllegalArgumentException("Expected item/tag/table ID multiplier=VALUE or total=VALUE");
            String id = VoidRules.normalize(parts[1].replaceFirst("^#", ""));
            if (id.isEmpty()) throw new IllegalArgumentException("Invalid rule ID");
            String[] setting = parts[2].split("=", 2);
            if (setting.length != 2 || !List.of("total", "multiplier").contains(setting[0]) || !NUMBER.matcher(setting[1]).matches())
                throw new IllegalArgumentException("Invalid consumption amount");
            String amount = setting[1];
            double scale = switch (amount.charAt(amount.length() - 1)) {
                case 'k' -> 1_000;
                case 'm' -> 1_000_000;
                case 'b' -> 1_000_000_000;
                default -> 1;
            };
            double number = Double.parseDouble(scale == 1 ? amount : amount.substring(0, amount.length() - 1)) * scale;
            if (!Double.isFinite(number) || number > Integer.MAX_VALUE) throw new IllegalArgumentException("Consumption out of range");
            return new Rule(parts[0], id, setting[0].equals("total"), number);
        }
    }
}
