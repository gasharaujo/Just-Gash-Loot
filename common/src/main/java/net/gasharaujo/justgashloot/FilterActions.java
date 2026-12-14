package net.gasharaujo.justgashloot;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
public final class FilterActions {
    private FilterActions() {}
    public static void handle(ServerPlayer player, FilterAction action) {
        if (!(player.containerMenu instanceof LootMenu menu) || menu.machine == null || menu.containerId != action.menu()
                || !menu.stillValid(player) || player.isSpectator() || action.query().length() > VoidRules.LENGTH
                || action.value().length() > VoidRules.LENGTH || action.operation() < 0 || action.operation() > 9) return;
        int operation = action.operation() % 5;
        boolean allowed = action.operation() >= 5;
        String error = "";
        var rules = new ArrayList<>(allowed ? menu.machine.voidAllowed() : menu.machine.voidRules());
        String value = allowed ? VoidRules.normalizeAllowed(action.value()) : VoidRules.normalize(action.value());
        if (operation == 4) {
            // Read the actual inventory on the server. This only copies the item's ID.
            int slot;
            try { slot = Integer.parseInt(action.value()); } catch (NumberFormatException invalid) { return; }
            if (slot < 0 || slot >= 36) return;
            var stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) return;
            value = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        }
        if (operation == 2 || operation == 4) {
            if (value.isEmpty() || !FilterPlatform.exists(player, value)) error = "unknown";
            else if (!rules.contains(value)) {
                if (rules.size() == VoidRules.LIMIT) error = "limit";
                else { rules.add(value); update(menu, allowed, rules); }
            }
        } else if (operation == 3 && rules.remove(value)) update(menu, allowed, rules);
        FilterNetwork.send(player, new FilterState(menu.containerId, action.operation() == 0, allowed, rules, action.query(), FilterPlatform.suggestions(player, action.query(), allowed), error));
    }
    private static void update(LootMenu menu, boolean allowed, List<String> rules) {
        if (allowed) menu.machine.setVoidAllowed(rules);
        else menu.machine.setVoidRules(rules);
    }
}
