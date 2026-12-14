package net.gasharaujo.justgashloot.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.gasharaujo.justgashloot.LootCatalogPacket;

public final class LootCatalogClient {
    private static final List<LootCatalogPacket.Page> incoming = new ArrayList<>();
    private static List<LootCatalogPacket.Page> catalog = List.of();
    private static Consumer<List<LootCatalogPacket.Page>> listener;

    public static void receive(LootCatalogPacket packet) {
        if (packet.first()) incoming.clear();
        incoming.addAll(packet.pages());
        if (!packet.last()) return;
        catalog = List.copyOf(incoming);
        incoming.clear();
        if (listener != null) listener.accept(catalog);
    }

    public static List<LootCatalogPacket.Page> current() { return catalog; }

    public static void listen(Consumer<List<LootCatalogPacket.Page>> next) { listener = next; }

    public static void clear() { incoming.clear(); catalog = List.of(); }
}
