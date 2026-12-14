package net.gasharaujo.justgashloot;

final class ClientInit {
    static void register(net.neoforged.bus.api.IEventBus bus) {
        if (net.neoforged.fml.loading.FMLEnvironment.getDist().isClient()) ClientOnly.register(bus);
    }
    private static final class ClientOnly {
        static void register(net.neoforged.bus.api.IEventBus bus) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                    (net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) ->
                            net.gasharaujo.justgashloot.client.LootCatalogClient.clear());
            bus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) -> {
                event.registerCategory(net.gasharaujo.justgashloot.client.LootKeys.CATEGORY);
                event.register(net.gasharaujo.justgashloot.client.LootKeys.DELETE_OUTPUT);
            });
            bus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) ->
                    {
                        event.register(ModContent.MENU.get(), net.gasharaujo.justgashloot.client.LootScreen::new);
                        event.register(ModContent.TRIAL_MENU.get(), net.gasharaujo.justgashloot.client.LootScreen::new);
                    });
        }
    }
}
