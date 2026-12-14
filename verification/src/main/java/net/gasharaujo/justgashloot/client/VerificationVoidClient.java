package net.gasharaujo.justgashloot.client;
import java.util.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.gasharaujo.justgashloot.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
public final class VerificationVoidClient {
    private static int stage, ticks, wait;
    private static com.mojang.blaze3d.platform.InputConstants.Key savedDeleteKey;
    private static void hover(LootScreen screen, int slot) throws Exception {
        var field = net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class.getDeclaredField("hoveredSlot");
        field.setAccessible(true); field.set(screen, slot < 0 ? null : screen.getMenu().slots.get(slot));
    }
    private static boolean key(LootScreen screen, int code) throws Exception {
        try { return (boolean) screen.getClass().getMethod("keyPressed", int.class, int.class, int.class).invoke(screen, code, 0, 0); }
        catch (NoSuchMethodException modern) {
            Class<?> type = Class.forName("net.minecraft.client.input.KeyEvent");
            return (boolean) screen.getClass().getMethod("keyPressed", type).invoke(screen, type.getConstructor(int.class, int.class, int.class).newInstance(code, 0, 0));
        }
    }
    private static Object field(Object object, String name) throws Exception { var field = object.getClass().getDeclaredField(name); field.setAccessible(true); return field.get(object); }
    private static FilterState state(FilterScreen screen) throws Exception { return (FilterState) field(screen, "state"); }
    private static EditBox input(FilterScreen screen) throws Exception { return (EditBox) field(screen, "input"); }
    private static void press(Button button) throws Exception {
        for (var method : button.getClass().getMethods()) if (method.getName().equals("onPress")) {
            if (method.getParameterCount() == 0) { method.invoke(button); return; }
            if (method.getParameterCount() == 1) { method.invoke(button, Class.forName("net.minecraft.client.input.MouseButtonInfo").getConstructor(int.class, int.class).newInstance(InputConstants.MOUSE_BUTTON_LEFT, 0)); return; }
        }
        throw new AssertionError("No button callback");
    }
    private static void add(FilterScreen screen) throws Exception {
        for (var child : screen.children()) if (child instanceof Button button && button.getMessage().getString().equals(Component.translatable("gui.justgashloot.void.add").getString())) { press(button); return; }
        throw new AssertionError("No Add button");
    }
    private static void power(LootScreen screen) throws Exception { press((Button) field(screen, "power")); }
    private static void compatibility(LootScreen screen) throws Exception {
        try {
            Class<?> type = Class.forName("org.anti_ad.mc.ipnext.integration.HintsManagerNG");
            Object manager = type.getField("INSTANCE").get(null);
            for (Class<?> target : List.of(LootScreen.class, LootMenu.class, FilterScreen.class, TabletScreen.class)) {
                var method = type.getDeclaredMethod("getIgnoredClass", Class.class); method.setAccessible(true);
                if (method.invoke(manager, target) == null) throw new AssertionError("IPN did not ignore " + target);
                Object hints = type.getMethod("getHints", Class.class).invoke(manager, target);
                if (!(boolean) hints.getClass().getMethod("getIgnore").invoke(hints)) throw new AssertionError("IPN inventory actions remain enabled for " + target);
            }
            Class<?> handler = Class.forName("org.anti_ad.mc.ipnext.gui.inject.ContainerScreenEventHandler");
            var widgets = (java.util.List<?>) handler.getMethod("getCurrentWidgets").invoke(handler.getField("INSTANCE").get(null));
            if (widgets != null && !widgets.isEmpty()) throw new AssertionError("IPN retained overlay widgets: " + widgets);
            System.out.println("JGL_IPN_COMPAT PASS ignored screens/menu and zero visible widgets");
        } catch (ClassNotFoundException absent) { System.out.println("JGL_IPN_COMPAT absent"); }
    }
    private static void inventory(FilterScreen screen) throws Exception {
        int x = (int) field(screen, "inventoryLeft"), y = (int) field(screen, "inventoryTop");
        var find = FilterScreen.class.getDeclaredMethod("inventorySlot", double.class, double.class); find.setAccessible(true);
        for (int row = 0; row < 4; row++) for (int col = 0; col < 9; col++) {
            int expected = row == 3 ? col : 9 + row * 9 + col;
            int sy = y + (row == 3 ? 58 : row * 18);
            if ((int) find.invoke(screen, x + col * 18 + 15.0, sy + 15.0) != expected)
                throw new AssertionError("Wrong inventory hitbox: " + expected);
            if ((int) find.invoke(screen, x + col * 18 + 16.0, sy + 15.0) != -1
                    || (int) find.invoke(screen, x + col * 18 + 15.0, sy + 16.0) != -1)
                throw new AssertionError("Gap accepted as inventory hitbox: " + expected);
        }
    }
    private static void inventoryClick(FilterScreen screen, boolean hotbar, int button, boolean shift) throws Exception {
        double x = (int) field(screen, "inventoryLeft") + (hotbar ? 8 * 18 : 0) + 8.0;
        double y = (int) field(screen, "inventoryTop") + (hotbar ? 58 : 0) + 8.0;
        try {
            var eventType = Class.forName("net.minecraft.client.input.MouseButtonEvent");
            var infoType = Class.forName("net.minecraft.client.input.MouseButtonInfo");
            var info = infoType.getConstructor(int.class, int.class).newInstance(button, shift ? 1 : 0);
            var event = eventType.getConstructor(double.class, double.class, infoType).newInstance(x, y, info);
            if (!(boolean) FilterScreen.class.getMethod("mouseClicked", eventType, boolean.class).invoke(screen, event, false))
                throw new AssertionError("Inventory mouse event was not consumed");
        } catch (ClassNotFoundException legacy) {
            // This version reads Shift from GLFW. Exercise its dispatch after the modifier lookup.
            var click = FilterScreen.class.getDeclaredMethod("inventoryClick", double.class, double.class, int.class, boolean.class);
            click.setAccessible(true);
            if (!(boolean) click.invoke(screen, x, y, button, shift)) throw new AssertionError("Inventory click was not consumed");
        }
    }
    private static void resize(Minecraft mc, int scale) throws Exception {
        mc.options.guiScale().set(scale);
        try { mc.getClass().getMethod("resizeGui").invoke(mc); } catch (NoSuchMethodException ignored) { mc.getClass().getMethod("resizeDisplay").invoke(mc); }
    }
    private static void capture(Minecraft mc, String name) throws Exception {
        var type = net.minecraft.client.Screenshot.class;
        for (var method : type.getMethods()) if (method.getName().equals("grab")) {
            java.util.function.Consumer<Object> callback = value -> {};
            if (method.getParameterCount() == 4) { method.invoke(null, mc.gameDirectory, name, VerificationClient.renderTarget(mc), callback); return; }
            if (method.getParameterCount() == 5) { method.invoke(null, mc.gameDirectory, name, VerificationClient.renderTarget(mc), 1, callback); return; }
        }
    }
    public static void tick(Minecraft mc) {
        try {
            if (++ticks > 1800) throw new AssertionError("Void UI timeout at stage " + stage);
            if (++wait < 15) return;
            if (stage == 0) { java.nio.file.Files.deleteIfExists(java.nio.file.Path.of("void-server-results.json")); mc.player.connection.sendCommand("jgluitest"); stage++; wait = 0; }
            else if (stage == 1 && ClientScreens.current(mc) instanceof LootScreen screen) {
                compatibility(screen);
                capture(mc, "jgl-void-button.png");
                power(screen); stage = 50; wait = 0;
            } else if (stage == 50 && ClientScreens.current(mc) instanceof LootScreen screen && screen.getMenu().paused) {
                if (!((Button) field(screen, "power")).getMessage().getString().equals("OFF")) return;
                stage = 53; wait = 0;
            } else if (stage == 53 && ClientScreens.current(mc) instanceof LootScreen screen) {
                capture(mc, "jgl-power-off.png"); stage = 52; wait = 0;
            } else if (stage == 52 && ClientScreens.current(mc) instanceof LootScreen screen) {
                power(screen); stage = 51; wait = 0;
            } else if (stage == 51 && ClientScreens.current(mc) instanceof LootScreen screen && !screen.getMenu().paused) {
                for (var child : screen.children()) if (child instanceof PlainTextButton button && button.getMessage().getString().equals("Void")) { press(button); stage++; wait = 0; break; }
                stage = 2;
            } else if (stage == 2 && ClientScreens.current(mc) instanceof FilterScreen screen) { input(screen).setValue("minecraft:dia"); stage++; wait = 0; }
            else if (stage == 3 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).suggestions().contains("minecraft:diamond")) {
                press(((Button[]) field(screen, "suggestions"))[0]);
                if (!input(screen).getValue().equals("minecraft:diamond")) throw new AssertionError("Autocomplete did not complete the item ID");
                add(screen); stage++; wait = 0;
            } else if (stage == 4 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).rules().contains("minecraft:diamond")) { input(screen).setValue("minecraft:not_real_jgl"); add(screen); stage++; wait = 0; }
            else if (stage == 5 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).error().equals("unknown")) {
                if (state(screen).rules().size() != 1) throw new AssertionError("Server accepted an unknown item");
                input(screen).setValue("#minecraft:planks"); stage++; wait = 0;
            } else if (stage == 6 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).suggestions().contains("#minecraft:planks")) { press(((Button[]) field(screen, "suggestions"))[0]); add(screen); stage++; wait = 0; }
            else if (stage == 7 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).rules().size() == 2) { press(((Button[]) field(screen, "rules"))[1]); stage++; wait = 0; }
            else if (stage == 8 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).rules().size() == 1) {
                inventory(screen);
                inventoryClick(screen, false, InputConstants.MOUSE_BUTTON_LEFT, false);
                inventoryClick(screen, true, InputConstants.MOUSE_BUTTON_RIGHT, true);
                stage = 18; wait = 0;
            } else if (stage == 18 && ClientScreens.current(mc) instanceof FilterScreen screen) {
                if (state(screen).rules().size() != 1) throw new AssertionError("Plain click or Shift+right click added a rule");
                inventoryClick(screen, false, InputConstants.MOUSE_BUTTON_LEFT, true);
                inventoryClick(screen, true, InputConstants.MOUSE_BUTTON_LEFT, true);
                stage = 20; wait = 0;
            } else if (stage == 20 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).rules().containsAll(List.of("minecraft:cobblestone", "minecraft:oak_log"))) {
                if (mc.player.getInventory().getItem(9).getCount() != 37 || mc.player.getInventory().getItem(8).getCount() != 12
                        || !mc.player.containerMenu.getCarried().isEmpty()) throw new AssertionError("Filter moved inventory items");
                FilterNetwork.request(new FilterAction(state(screen).menu(), 3, "minecraft:cobblestone", ""));
                FilterNetwork.request(new FilterAction(state(screen).menu(), 3, "minecraft:oak_log", "")); stage = 21; wait = 0;
            } else if (stage == 21 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).rules().size() == 1) { input(screen).setValue("res c"); stage = 22; wait = 0; }
            else if (stage == 22 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).suggestions().contains("#c:ores")) { input(screen).setValue("plank mine"); stage = 23; wait = 0; }
            else if (stage == 23 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).suggestions().contains("#minecraft:planks")) { input(screen).setValue("#minecraft:planks"); add(screen); stage = 9; wait = 0; }
            else if (stage == 9 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).rules().size() == 2) { press((Button) field(screen, "mode")); stage = 30; wait = 0; }
            else if (stage == 30 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).allowed()) {
                input(screen).setValue("@loot=2"); stage = 31; wait = 0;
            } else if (stage == 31 && ClientScreens.current(mc) instanceof FilterScreen screen
                    && state(screen).suggestions().contains("@minecraft:looting=2")) {
                input(screen).setValue("@minecraft:looting=2"); add(screen); stage = 32; wait = 0;
            } else if (stage == 32 && ClientScreens.current(mc) instanceof FilterScreen screen
                    && state(screen).rules().contains("@minecraft:looting=2")) {
                System.out.println("JGL_VOID_WHITELIST PASS");
                press((Button) field(screen, "mode")); stage = 33; wait = 0;
            } else if (stage == 33 && ClientScreens.current(mc) instanceof FilterScreen screen && !state(screen).allowed()
                    && state(screen).rules().size() == 2) { resize(mc, 2); stage = 10; wait = 0; }
            else if (stage == 10) { capture(mc, "jgl-void-scale-2.png"); resize(mc, 3); stage++; wait = 0; }
            else if (stage == 11 && ClientScreens.current(mc) instanceof FilterScreen screen) {
                capture(mc, "jgl-void-scale-3.png");
                FilterNetwork.request(new FilterAction(state(screen).menu() + 1, 3, "minecraft:diamond", ""));
                mc.player.connection.sendCommand("jglvoidassert"); stage++; wait = 0;
            } else if (stage == 12 && ClientScreens.current(mc) instanceof FilterScreen screen && java.nio.file.Files.exists(java.nio.file.Path.of("void-server-results.json"))) {
                var report = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(java.nio.file.Path.of("void-server-results.json"))).getAsJsonObject();
                if (!report.get("passed").getAsBoolean()) throw new AssertionError("Server rules or native persistence did not match");
                mc.getWindow().setWindowed(960, 720); resize(mc, 3); stage = 30; wait = 0;
            } else if (stage == 30 && ClientScreens.current(mc) instanceof FilterScreen screen) {
                inventory(screen); inventoryClick(screen, false, InputConstants.MOUSE_BUTTON_LEFT, true); capture(mc, "jgl-void-compact.png"); stage = 31; wait = 0;
            } else if (stage == 31 && ClientScreens.current(mc) instanceof FilterScreen screen && state(screen).rules().contains("minecraft:cobblestone")) {
                FilterNetwork.request(new FilterAction(state(screen).menu(), 3, "minecraft:cobblestone", ""));
                screen.onClose(); stage = 13; wait = 0;
            } else if (stage == 13) {
                if (!(ClientScreens.current(mc) instanceof LootScreen) || !(mc.player.containerMenu instanceof LootMenu)) throw new AssertionError("Returning from the filter lost the machine menu");
                if (java.util.Arrays.stream(mc.options.keyMappings).noneMatch(mapping -> mapping == LootKeys.DELETE_OUTPUT)
                        || LootKeys.DELETE_OUTPUT.getDefaultKey().getValue() != InputConstants.KEY_DELETE) throw new AssertionError("Delete key was not registered in Controls");
                savedDeleteKey = LootKeys.DELETE_OUTPUT.getKey();
                LootKeys.DELETE_OUTPUT.setKey(InputConstants.getKey("key.keyboard.delete"));
                net.minecraft.client.KeyMapping.resetMapping();
                hover((LootScreen) ClientScreens.current(mc), LootMenu.PLAYER); key((LootScreen) ClientScreens.current(mc), InputConstants.KEY_DELETE); stage = 60; wait = 0;
            } else if (stage == 60 && ClientScreens.current(mc) instanceof LootScreen screen) {
                if (mc.player.getInventory().getItem(9).getCount() != 37 || screen.getMenu().counts[2] != Long.MAX_VALUE) throw new AssertionError("Delete changed player items or another output");
                hover(screen, 2); if (!key(screen, InputConstants.KEY_DELETE)) throw new AssertionError("Delete was not handled over an output"); stage = 61; wait = 0;
            } else if (stage == 61 && ClientScreens.current(mc) instanceof LootScreen screen && screen.getMenu().counts[2] == 0) {
                if (screen.getMenu().slots.get(2).hasItem()) throw new AssertionError("Deleted output icon remained visible");
                LootKeys.DELETE_OUTPUT.setKey(InputConstants.getKey("key.keyboard.backspace"));
                net.minecraft.client.KeyMapping.resetMapping(); hover(screen, 1); key(screen, InputConstants.KEY_DELETE); stage = 62; wait = 0;
            } else if (stage == 62 && ClientScreens.current(mc) instanceof LootScreen screen) {
                if (screen.getMenu().counts[1] != 2_147_483_649L) throw new AssertionError("Previous Delete key still deletes after rebinding");
                hover(screen, 1); if (!key(screen, InputConstants.KEY_BACKSPACE)) throw new AssertionError("Rebound key was not handled"); stage = 63; wait = 0;
            } else if (stage == 63 && ClientScreens.current(mc) instanceof LootScreen screen && screen.getMenu().counts[1] == 0) {
                if (screen.getMenu().counts[0] != 123456 || mc.player.getInventory().getItem(9).getCount() != 37) throw new AssertionError("Rebound delete changed neighboring stock or inventory");
                capture(mc, "jgl-delete-output.png"); finish(mc, null); stage = 99;
            }
        } catch (Throwable error) { error.printStackTrace(); finish(mc, error); stage = 99; }
    }
    private static void finish(Minecraft mc, Throwable error) {
        if (savedDeleteKey != null) { LootKeys.DELETE_OUTPUT.setKey(savedDeleteKey); net.minecraft.client.KeyMapping.resetMapping(); }
        var result = new com.google.gson.JsonObject(); result.addProperty("passed", error == null); result.addProperty("stage", stage);
        if (error != null) result.addProperty("failure", error.toString());
        else for (String check : List.of("deleteKeyRegistered", "deleteHoveredOutput", "deleteLongMaximumSync", "deleteProtectsPlayerInventory", "deleteKeyRebinding", "powerPauseResumeSync", "inventoryHitboxes36", "inventoryShiftClick", "inventoryPreserved", "unorderedTagSearch", "voidTextButton", "itemAutocomplete", "tagAutocomplete", "serverValidation", "addRemoveRules", "wrongMenuRejected", "nativePersistence", "scale2", "scale3", "compact320", "returnToMachine")) result.addProperty(check, true);
        try { java.nio.file.Files.writeString(java.nio.file.Path.of("void-ui-results.json"), new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(result) + "\n"); }
        catch (java.io.IOException failure) { throw new RuntimeException(failure); }
        System.out.println("JGL_VOID_UI " + (error == null ? "PASS" : "FAIL") + " stage=" + stage); mc.stop();
    }
}
