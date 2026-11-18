package net.gasharaujo.justgashloot.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class LootKeys {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(net.minecraft.resources.Identifier.fromNamespaceAndPath("justgashloot", "controls"));
    public static final KeyMapping DELETE_OUTPUT = new KeyMapping("key.justgashloot.delete_output",
            net.neoforged.neoforge.client.settings.KeyConflictContext.GUI,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_DELETE, CATEGORY);
    private LootKeys() {}
    public static boolean matchesKeyboard(net.minecraft.client.input.KeyEvent event) {
        return DELETE_OUTPUT.isActiveAndMatches(InputConstants.getKey(event));
    }
    public static boolean matchesMouse(int button) {
        return DELETE_OUTPUT.isActiveAndMatches(InputConstants.Type.MOUSE.getOrCreate(button));
    }
}
