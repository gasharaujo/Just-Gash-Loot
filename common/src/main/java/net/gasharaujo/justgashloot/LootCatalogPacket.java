package net.gasharaujo.justgashloot;

import java.util.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public record LootCatalogPacket(boolean first, boolean last, List<Page> pages) {
    public record Page(String table, int number, List<String> items) {}
    private static final int ITEMS = 27, PAGES = 24, ID_LENGTH = 256;

    public void write(FriendlyByteBuf out) {
        out.writeBoolean(first);
        out.writeBoolean(last);
        out.writeVarInt(pages.size());
        for (var page : pages) {
            out.writeUtf(page.table, ID_LENGTH);
            out.writeVarInt(page.number);
            out.writeVarInt(page.items.size());
            for (String item : page.items) out.writeUtf(item, ID_LENGTH);
        }
    }

    public static LootCatalogPacket read(FriendlyByteBuf in) {
        boolean first = in.readBoolean(), last = in.readBoolean();
        List<Page> pages = new ArrayList<>();
        for (int i = 0, size = count(in, PAGES); i < size; i++) {
            String table = in.readUtf(ID_LENGTH);
            int number = in.readVarInt();
            List<String> items = new ArrayList<>();
            for (int j = 0, itemCount = count(in, ITEMS); j < itemCount; j++) items.add(in.readUtf(ID_LENGTH));
            pages.add(new Page(table, number, List.copyOf(items)));
        }
        return new LootCatalogPacket(first, last, List.copyOf(pages));
    }

    private static int count(FriendlyByteBuf in, int max) {
        int count = in.readVarInt();
        if (count < 0 || count > max) throw new IllegalArgumentException("Invalid loot catalog packet");
        return count;
    }

    static void sync(List<ServerPlayer> players) {
        if (players.isEmpty()) return;
        List<Page> pages = new ArrayList<>();
        for (var table : LootContents.catalog(LootRuntime.level(players.get(0))).entrySet()) {
            if (table.getKey().length() > ID_LENGTH) continue;
            var items = table.getValue().stream().filter(id -> id.length() <= ID_LENGTH).toList();
            for (int i = 0; i < items.size(); i += ITEMS) {
                pages.add(new Page(table.getKey(), i / ITEMS, items.subList(i, Math.min(i + ITEMS, items.size()))));
            }
        }
        for (int i = 0; i == 0 || i < pages.size(); i += PAGES) {
            int end = Math.min(i + PAGES, pages.size());
            LootCatalogPacket packet = new LootCatalogPacket(i == 0, end == pages.size(), List.copyOf(pages.subList(i, end)));
            for (var player : players) TabletNetwork.sendCatalog(player, packet);
        }
    }
}
