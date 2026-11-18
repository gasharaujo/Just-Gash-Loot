package net.gasharaujo.justgashloot.client;
import java.util.ArrayList;
import java.util.List;
import net.gasharaujo.justgashloot.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

@org.anti_ad.mc.ipn.api.IPNIgnore
@yalter.mousetweaks.api.MouseTweaksIgnore
public final class LootScreen extends AbstractContainerScreen<LootMenu> {
    public LootScreen(LootMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = LootMenu.WIDTH; imageHeight = LootMenu.HEIGHT;
        inventoryLabelY = 129;
    }
    private net.minecraft.client.gui.components.PlainTextButton power;
    @Override protected void init() {
        super.init();
        power = addRenderableWidget(new net.minecraft.client.gui.components.PlainTextButton(leftPos + 110, topPos + 6, 24, 10,
                powerLabel(), button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0), font) {
            // PlainTextButton caches its constructor text; render the synchronized current message.
            @Override public void renderWidget(GuiGraphics graphics, int x, int y, float partial) {
                Component text = getMessage();
                if (isHoveredOrFocused()) text = text.copy().withStyle(net.minecraft.ChatFormatting.UNDERLINE);
                graphics.drawString(LootScreen.this.font, text, getX(), getY(), 0xFFFFFFFF);
            }
        });
        power.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("gui.justgashloot.power.help")));
        Component label = Component.literal("Void").withStyle(net.minecraft.ChatFormatting.DARK_GRAY);
        addRenderableWidget(new net.minecraft.client.gui.components.PlainTextButton(leftPos + imageWidth - 8 - font.width(label), topPos + 6, font.width(label), 10,
                label, button -> FilterNetwork.request(new FilterAction(menu.containerId, 0, "", "")), font));
    }
    @Override protected void renderBg(GuiGraphics graphics, float partial, int x, int y) { frame(graphics); }
    @Override public void render(GuiGraphics graphics, int x, int y, float partial) {
        renderBackground(graphics, x, y, partial); super.render(graphics, x, y, partial); renderTooltip(graphics, x, y);
    }
    private boolean deleteOutput(Slot slot) {
        if (slot == null || slot.index < 0 || slot.index >= LootMenu.UPGRADES || !slot.hasItem()
                || minecraft.player == null || minecraft.player.isSpectator() || minecraft.gameMode == null) return false;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, LootMenu.DELETE_OUTPUT_BASE + slot.index);
        return true;
    }
    @Override public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (LootKeys.matchesKeyboard(key, scanCode) && deleteOutput(hoveredSlot)) return true;
        return super.keyPressed(key, scanCode, modifiers);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (LootKeys.matchesMouse(button)) for (Slot slot : menu.slots)
            if (isHovering(slot.x, slot.y, 16, 16, x, y) && deleteOutput(slot)) return true;
        return super.mouseClicked(x, y, button);
    }
    private Component powerLabel() {
        return Component.literal(menu.paused ? "OFF" : "ON").withStyle(menu.paused ? net.minecraft.ChatFormatting.DARK_RED : net.minecraft.ChatFormatting.DARK_GREEN);
    }
    @Override protected void containerTick() { super.containerTick(); power.setMessage(powerLabel()); }
    private void frame(GuiGraphics graphics) {

        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + 176, y + 222, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + 175, y + 221, 0xFFFFFFFF);
        graphics.fill(x + 3, y + 3, x + 175, y + 221, 0xFF555555);
        graphics.fill(x + 3, y + 3, x + 173, y + 219, 0xFFC6C6C6);
        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1, sy = y + slot.y - 1;
            graphics.fill(sx, sy, sx + 18, sy + 18, 0xFFFFFFFF);
            graphics.fill(sx, sy, sx + 17, sy + 17, 0xFF373737);
            graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }
    }
    @Override protected void renderLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(font, font.plainSubstrByWidth(title.getString(), 96), 8, 6, 0xFF404040, false);
        graphics.drawString(font, Component.translatable("gui.justgashloot.upgrades"), 8, 93, 0xFF404040, false);
        graphics.drawString(font, playerInventoryTitle, 8, 129, 0xFF404040, false);
        if (menu.trial) graphics.drawString(font, Component.translatable("gui.justgashloot.keys"), 115, 93, 0xFF404040, false);
        for (int i = 0; i < 36; i++) count(graphics, menu.slots.get(i));
    }

    private void count(GuiGraphics graphics, Slot slot) {
        long amount = menu.counts[slot.index];
        if (amount <= 1 || !slot.hasItem()) return;
        String count = LootRules.compact(amount);
        float scale = Math.min(1F, 17F / font.width(count));
        graphics.pose().pushPose();
        graphics.pose().translate(slot.x + 17 - font.width(count) * scale, slot.y + 16 - 8 * scale, 250);
        graphics.pose().scale(scale, scale, 1F);
        graphics.drawString(font, count, 0, 0, 0xFFFFFFFF, true);
        graphics.pose().popPose();
    }
    @Override protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> result = new ArrayList<>(super.getTooltipFromContainerItem(stack));
        if (hoveredSlot != null && hoveredSlot.index < LootMenu.UPGRADES) {
            result.add(Component.translatable("gui.justgashloot.count", java.text.NumberFormat.getIntegerInstance().format(menu.counts[hoveredSlot.index])));
            if (!LootKeys.DELETE_OUTPUT.isUnbound()) result.add(Component.translatable("gui.justgashloot.delete_hint", LootKeys.DELETE_OUTPUT.getTranslatedKeyMessage()).withStyle(net.minecraft.ChatFormatting.DARK_RED));
        }
        if (menu.trial && hoveredSlot != null && hoveredSlot.index == 40) result.add(Component.translatable("gui.justgashloot.key_help"));
        return result;
    }
}
