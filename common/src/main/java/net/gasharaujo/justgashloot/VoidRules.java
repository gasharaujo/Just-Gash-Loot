package net.gasharaujo.justgashloot;

import java.util.*;
import java.util.regex.Pattern;

/** Persistent item IDs and #item-tag IDs. An empty list keeps all generated items. */
public final class VoidRules {
    public static final int LIMIT = 64, LENGTH = 256;
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9/._-]+");
    private VoidRules() {}
    /** Search tokens may occur in any order; saved rules still require a complete ID. */
    public static boolean matchesSearch(String value, String query) {
        String text = query.strip().toLowerCase(Locale.ROOT);
        if (text.startsWith("#")) {
            if (!value.startsWith("#")) return false;
            text = text.substring(1).strip();
        }
        for (String token : text.split("\\s+")) if (!value.contains(token)) return false;
        return true;
    }
    public static String normalize(String text) {
        if (text == null || text.length() > LENGTH) return "";
        String value = text.strip().toLowerCase(Locale.ROOT);
        boolean tag = value.startsWith("#");
        String id = tag ? value.substring(1) : value;
        if (!id.contains(":")) id = "minecraft:" + id;
        return ID.matcher(id).matches() && (tag ? id.length() < LENGTH : id.length() <= LENGTH) ? (tag ? "#" : "") + id : "";
    }
    static String normalizeAllowed(String text) {
        if (text == null || text.length() > LENGTH) return "";
        String value = text.strip();
        if (!value.startsWith("@")) return normalize(value);
        try {
            var rule = EnchantmentRule.parse(value.substring(1));
            String result = "@" + rule.id() + (rule.level() == 0 ? "" : "=" + rule.level());
            return result.length() <= LENGTH ? result : "";
        } catch (IllegalArgumentException invalid) { return ""; }
    }

    public static List<String> restore(List<String> entries) { return restore(entries, false); }

    static List<String> restore(List<String> entries, boolean allowed) {
        var result = new LinkedHashSet<String>();
        if (entries != null) for (String entry : entries) {
            String id = allowed ? normalizeAllowed(entry) : normalize(entry);
            if (!id.isEmpty()) result.add(id);
            if (result.size() == LIMIT) break;
        }
        return new ArrayList<>(result);
    }

    record EnchantmentRule(String id, int level) {
        static EnchantmentRule parse(String text) {
            int split = text.indexOf('=');
            String id = VoidRules.normalize(split < 0 ? text : text.substring(0, split));
            int level = split < 0 ? 0 : Integer.parseInt(text.substring(split + 1).strip());
            if (id.isEmpty() || id.startsWith("#") || split >= 0 && level <= 0) throw new IllegalArgumentException("Invalid enchantment rule");
            return new EnchantmentRule(id, level);
        }
    }
}
