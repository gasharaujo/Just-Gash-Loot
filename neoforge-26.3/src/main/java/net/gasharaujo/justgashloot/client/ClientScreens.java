package net.gasharaujo.justgashloot.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class ClientScreens {
    private ClientScreens() {}

    public static Screen current(Minecraft minecraft) {
        return minecraft.gui.screen();
    }

    static void open(Minecraft minecraft, Screen screen) {
        minecraft.gui.setScreen(screen);
    }
}
