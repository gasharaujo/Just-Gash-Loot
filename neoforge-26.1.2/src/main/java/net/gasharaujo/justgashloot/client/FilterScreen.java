package net.gasharaujo.justgashloot.client;
import net.gasharaujo.justgashloot.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
@org.anti_ad.mc.ipn.api.IPNIgnore
@yalter.mousetweaks.api.MouseTweaksIgnore
public final class FilterScreen extends Screen {
    private final LootScreen parent;
    private FilterState state;
    private EditBox input;
    private Button[] suggestions, rules;
    private Button previous, next, mode;
    private int left, top, panelWidth, contentWidth, panelHeight, inventoryLeft, inventoryTop, rulesTop, rulesLabel, footer, first, suggestionFirst, delay = -1;
    public FilterScreen(LootScreen parent, FilterState state) { super(Component.translatable("gui.justgashloot.void.title")); this.parent = parent; this.state = state; }
    @Override protected void init() {
        String query = input == null ? state.query() : input.getValue();
        panelWidth = Math.min(460, width - 16); left = (width - panelWidth) / 2;
        boolean wide = panelWidth >= 400, compact = !wide && height < 334;
        contentWidth = wide ? panelWidth - 184 : panelWidth;
        panelHeight = wide ? 228 : compact ? 240 : 326;
        top = Math.max(0, (height - panelHeight) / 2);
        suggestions = new Button[compact ? 1 : 3]; rules = new Button[compact ? 2 : 4];
        rulesLabel = compact ? 74 : 106; rulesTop = compact ? 86 : 120;
        footer = panelHeight - 26;
        inventoryLeft = wide ? left + contentWidth + 6 : left + (panelWidth - 162) / 2;
        inventoryTop = top + (wide ? 48 : compact ? 134 : 216);
        input = addRenderableWidget(new EditBox(font, left + 8, top + 32, contentWidth - 76, 18, Component.translatable("gui.justgashloot.void.input")));
        input.setMaxLength(VoidRules.LENGTH); input.setHint(Component.translatable("gui.justgashloot.void.input")); input.setValue(query);
        input.setResponder(value -> delay = 4);
        addRenderableWidget(Button.builder(Component.translatable("gui.justgashloot.void.add"), button -> request(2, input.getValue())).bounds(left + contentWidth - 64, top + 32, 56, 18).build());
        for (int i = 0; i < suggestions.length; i++) {
            final int row = i;
            suggestions[i] = addRenderableWidget(Button.builder(Component.empty(), button -> {
                int index = suggestionFirst + row; if (index < state.suggestions().size()) input.setValue(state.suggestions().get(index));
            }).bounds(left + 8, top + 54 + i * 16, contentWidth - 16, 16).build());
        }
        for (int i = 0; i < rules.length; i++) {
            final int row = i;
            rules[i] = addRenderableWidget(Button.builder(Component.empty(), button -> {
                int index = first + row; if (index < state.rules().size()) request(3, state.rules().get(index));
            }).bounds(left + 8, top + rulesTop + i * 18, contentWidth - 16, 18).build());
        }
        previous = addRenderableWidget(Button.builder(Component.literal("<"), button -> page(-rules.length)).bounds(left + 8, top + footer, 32, 20).build());
        next = addRenderableWidget(Button.builder(Component.literal(">"), button -> page(rules.length)).bounds(left + 44, top + footer, 32, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose()).bounds(left + panelWidth - 88, top + footer, 80, 20).build());
        mode = addRenderableWidget(Button.builder(Component.empty(), button -> {
            delay = -1;
            input.setValue("");
            delay = -1;
            FilterNetwork.request(new FilterAction(state.menu(), state.allowed() ? 1 : 6, "", ""));
        }).bounds(left + panelWidth - 108, top + 3, 100, 18).build());
        refresh(); setInitialFocus(input);
    }
    private void request(int operation, String value) { if (operation >= 2) delay = -1; FilterNetwork.request(new FilterAction(state.menu(), operation + (state.allowed() ? 5 : 0), value, input.getValue())); }
    public void accept(FilterState value) {
        var candidates = input != null && !input.getValue().equals(value.query()) ? state.suggestions() : value.suggestions();
        if (state.allowed() != value.allowed()) first = 0;
        state = new FilterState(value.menu(), true, value.allowed(), value.rules(), value.query(), candidates, value.error());
        first = Math.min(first, Math.max(0, (state.rules().size() - 1) / rules.length * rules.length)); suggestionFirst = 0;
        if (input != null) refresh();
    }
    private void refresh() {
        mode.setMessage(Component.translatable(state.allowed() ? "gui.justgashloot.void.whitelist" : "gui.justgashloot.void.blacklist"));
        for (int i = 0; i < suggestions.length; i++) {
            int index = suggestionFirst + i; boolean visible = index < state.suggestions().size(); suggestions[i].visible = visible;
            if (visible) { String id = state.suggestions().get(index); suggestions[i].setMessage(Component.literal(font.plainSubstrByWidth(id, contentWidth - 30))); suggestions[i].setTooltip(Tooltip.create(Component.literal(id))); }
        }
        for (int i = 0; i < rules.length; i++) {
            int index = first + i; boolean visible = index < state.rules().size(); rules[i].visible = visible;
            if (visible) { String id = state.rules().get(index); rules[i].setMessage(Component.literal("\u00d7 " + font.plainSubstrByWidth(id, contentWidth - 40))); rules[i].setTooltip(Tooltip.create(Component.literal(id).append(" — ").append(Component.translatable("gui.justgashloot.void.remove")))); }
        }
        previous.active = first > 0; next.active = first + rules.length < state.rules().size();
    }
    private void page(int amount) { first = Math.max(0, Math.min(Math.max(0, (state.rules().size() - 1) / rules.length * rules.length), first + amount)); refresh(); }
    @Override public boolean mouseScrolled(double x, double y, double horizontal, double delta) {
        if (y >= top + 54 && y < top + 54 + suggestions.length * 16) { suggestionFirst = Math.max(0, Math.min(Math.max(0, state.suggestions().size() - suggestions.length), suggestionFirst + (delta > 0 ? -1 : 1))); refresh(); }
        else if (x < left + contentWidth && y < top + footer) page(delta > 0 ? -rules.length : rules.length);
        return true;
    }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int key = event.key();
        if (input.isFocused() && key == 258 && !state.suggestions().isEmpty()) { input.setValue(state.suggestions().get(suggestionFirst)); return true; }
        if (input.isFocused() && (key == 257 || key == 335)) { request(2, input.getValue()); return true; }
        return super.keyPressed(event);
    }
    private int inventorySlot(double x, double y) {
        double dx = x - inventoryLeft, dy = y - inventoryTop;
        if (dx < 0 || dx >= 162 || dy < 0 || dx % 18 >= 16) return -1;
        int col = (int) (dx / 18);
        if (dy >= 58 && dy < 74) return col;
        if (dy >= 54 || dy % 18 >= 16) return -1;
        return 9 + (int) (dy / 18) * 9 + col;
    }
    private boolean inventoryClick(double x, double y, int button, boolean shift) {
        int slot = inventorySlot(x, y);
        if (slot < 0) return false;
        if (button == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT && shift && !minecraft.player.getInventory().getItem(slot).isEmpty()) request(4, Integer.toString(slot));
        return true;
    }
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (inventoryClick(event.x(), event.y(), event.button(), event.hasShiftDown())) return true;
        return super.mouseClicked(event, doubleClick);
    }
    private void drawInventory(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, Component.translatable("gui.justgashloot.void.inventory"), inventoryLeft, inventoryTop - 12, 0xFFFFFFFF, false);
        for (int row = 0; row < 4; row++) for (int col = 0; col < 9; col++) {
            int slot = row == 3 ? col : 9 + row * 9 + col;
            int x = inventoryLeft + col * 18, y = inventoryTop + (row == 3 ? 58 : row * 18);
            graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF777777);
            graphics.fill(x, y, x + 16, y + 16, 0xFF202020);
            var stack = minecraft.player.getInventory().getItem(slot);
            graphics.item(stack, x, y); graphics.itemDecorations(font, stack, x, y);
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) graphics.fill(x, y, x + 16, y + 16, 0x55FFFFFF);
        }
        int hovered = inventorySlot(mouseX, mouseY);
        if (hovered >= 0) {
            var stack = minecraft.player.getInventory().getItem(hovered);
            if (!stack.isEmpty()) graphics.setTooltipForNextFrame(font, stack, mouseX, mouseY);
        }
    }
    @Override public void tick() {
        super.tick();
        if (minecraft.player == null || !(minecraft.player.containerMenu instanceof LootMenu menu) || menu.containerId != state.menu()) { minecraft.setScreen(null); return; }
        if (delay > 0 && --delay == 0) { delay = -1; request(1, ""); }
    }
    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        graphics.fill(0, 0, width, height, 0xB0101010); graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xFF303030);
        graphics.text(font, title, left + 8, top + 7, 0xFFFFFFFF, false);
        graphics.text(font, font.plainSubstrByWidth(Component.translatable(state.error().isEmpty() ? (state.allowed() ? "gui.justgashloot.void.allow_help" : "gui.justgashloot.void.help") : "gui.justgashloot.void." + state.error()).getString(), contentWidth - 16), left + 8, top + 19, state.error().isEmpty() ? 0xFFCCCCCC : 0xFFFF7777, false);
        graphics.text(font, Component.translatable("gui.justgashloot.void.rules", state.rules().size(), VoidRules.LIMIT), left + 8, top + rulesLabel, 0xFFFFFFFF, false);
        if (state.rules().isEmpty()) graphics.text(font, Component.translatable("gui.justgashloot.void.empty"), left + 8, top + rulesTop + 4, 0xFFCCCCCC, false);
        super.extractRenderState(graphics, mouseX, mouseY, partial);
        drawInventory(graphics, mouseX, mouseY);
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
