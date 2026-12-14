package net.gasharaujo.justgashloot;

final class ClientInit {
    static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) ClientOnly.register(bus);
    }
    private static final class ClientOnly {
        static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                    (net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) ->
                            net.gasharaujo.justgashloot.client.LootCatalogClient.clear());
            bus.addListener((net.minecraftforge.client.event.RegisterKeyMappingsEvent event) -> {
                event.register(net.gasharaujo.justgashloot.client.LootKeys.DELETE_OUTPUT);
            });
            bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) -> event.enqueueWork(() ->
                    net.minecraft.client.gui.screens.MenuScreens.register(ModContent.MENU.get(), net.gasharaujo.justgashloot.client.LootScreen::new)));
        }
    }
}
