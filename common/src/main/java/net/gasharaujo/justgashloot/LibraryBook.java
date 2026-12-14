package net.gasharaujo.justgashloot;

import com.google.gson.Gson;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;

/** One collection per real player, shared by all tablets in this world. */
public final class LibraryBook {
    private static final Gson JSON = new Gson();
    private static final Codec<Entry> ENTRY_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf().fieldOf("Tables").forGetter(Entry::tables),
            Codec.STRING.optionalFieldOf("Active", "").forGetter(Entry::active),
            Codec.unboundedMap(Codec.STRING, Codec.STRING.listOf()).optionalFieldOf("Sources", Map.of()).forGetter(e -> e.sources),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("VaultKeys", Map.of()).forGetter(e -> e.keys),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("VaultKeyCounts", Map.of()).forGetter(e -> e.keyCounts),
            Codec.intRange(0, 49).optionalFieldOf("ChestsForCore", 0).forGetter(e -> e.chestsForCore)
    ).apply(instance, Entry::restore));
    public static final Codec<LibraryBook> CODEC = Codec.unboundedMap(Codec.STRING, ENTRY_CODEC).xmap(LibraryBook::restore, value -> value.players);
    final Map<String, Entry> players = new TreeMap<>();
    public static final class Entry {
        final SortedSet<String> tables = new TreeSet<>();
        final Map<String, List<String>> sources = new TreeMap<>();
        final Map<String, String> keys = new TreeMap<>();
        final Map<String, Integer> keyCounts = new TreeMap<>();
        String active = "";
        private int chestsForCore;

        boolean openedChest() {
            if (++chestsForCore < 50) return false;
            chestsForCore = 0;
            return true;
        }

        public List<String> tables() { return List.copyOf(tables); }
        public String active() { return active; }
        public void capture(String id) { tables.add(id); active = id; }
        public record Capture(int count, boolean learned, boolean duplicate) {}
        public Capture learn(String id, String source, String key, int keyCount, int required) {
            if (!key.isEmpty()) { keys.put(id, key); keyCounts.put(id, Math.max(1, Math.min(64, keyCount))); }
            if (tables.contains(id)) { active = id; return new Capture(required, true, false); }
            List<String> seen = sources.computeIfAbsent(id, ignored -> new ArrayList<>());
            boolean duplicate = seen.contains(source);
            if (!duplicate && seen.size() < 10000) seen.add(source);
            int count = seen.size();
            if (count >= required) { capture(id); sources.remove(id); return new Capture(count, true, duplicate); }
            return new Capture(count, false, duplicate);
        }
        public String key(String id) { return keys.getOrDefault(id, TrialKeys.vanillaRequirement(id)); }
        public int keyCount(String id) { return keyCounts.getOrDefault(id, 1); }
        public boolean select(String id) { if (!tables.contains(id)) return false; active = id; return true; }
        private static Entry restore(List<String> tables, String active, Map<String, List<String>> sources, Map<String, String> keys, Map<String, Integer> counts, int chestsForCore) {
            Entry result = new Entry();
            result.chestsForCore = chestsForCore;
            for (String id : tables) if (id.length() <= 256 && LootRuntime.validId(id)) result.tables.add(id);
            if (result.tables.contains(active)) result.active = active;
            result.sources.putAll(sources); result.keys.putAll(keys); result.keyCounts.putAll(counts); result.sanitize();
            return result;
        }
        private void sanitize() {
            chestsForCore = Math.max(0, Math.min(49, chestsForCore));
            sources.entrySet().removeIf(e -> !LootRuntime.validId(e.getKey()) || e.getKey().length() > 256 || tables.contains(e.getKey()) || e.getValue() == null);
            sources.replaceAll((id, seen) -> new ArrayList<>(seen.stream().filter(s -> s != null && s.length() <= 512).distinct().limit(10000).toList()));
            keys.entrySet().removeIf(e -> e.getValue() == null || !LootRuntime.validId(e.getKey()) || !LootRuntime.validId(e.getValue()));
            keyCounts.entrySet().removeIf(e -> !keys.containsKey(e.getKey()) || e.getValue() == null || e.getValue() < 1 || e.getValue() > 64);
        }
    }
    private static LibraryBook restore(Map<String, Entry> players) {
        LibraryBook result = new LibraryBook();
        for (var entry : players.entrySet()) { UUID.fromString(entry.getKey()); result.players.put(entry.getKey(), entry.getValue()); }
        return result;
    }
    public Entry player(UUID uuid) { return players.computeIfAbsent(uuid.toString(), ignored -> new Entry()); }
    String encode() { return JSON.toJson(this); }
    static LibraryBook decode(String text) {
        if (text.isEmpty()) return new LibraryBook();
        LibraryBook book = JSON.fromJson(text, LibraryBook.class);
        if (book == null) throw new IllegalArgumentException("Missing tablet library");
        for (var entry : book.players.entrySet()) {
            UUID.fromString(entry.getKey());
            Entry data = entry.getValue();
            data.tables.removeIf(id -> id == null || id.length() > 256 || !LootRuntime.validId(id));
            if (!data.tables.contains(data.active)) data.active = "";
            data.sanitize();
        }
        return book;
    }
}
