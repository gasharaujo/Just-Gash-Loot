package net.gasharaujo.justgashloot.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class LootKeys {
    public static final String CATEGORY = "key.categories.justgashloot";
    public static final KeyMapping DELETE_OUTPUT = new KeyMapping("key.justgashloot.delete_output",
            net.neoforged.neoforge.client.settings.KeyConflictContext.GUI,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_DELETE, CATEGORY);
    private LootKeys() {}
    public static boolean matchesKeyboard(int key, int scanCode) {
        return DELETE_OUTPUT.isActiveAndMatches(InputConstants.getKey(key, scanCode));
    }
    public static boolean matchesMouse(int button) {
        return DELETE_OUTPUT.isActiveAndMatches(InputConstants.Type.MOUSE.getOrCreate(button));
    }
}
