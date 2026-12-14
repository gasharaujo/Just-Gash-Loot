package net.gasharaujo.justgashloot;
@net.neoforged.fml.common.Mod(JustGashLoot.MOD_ID)
public final class JustGashLoot {
    public static final String MOD_ID = "justgashloot";
    public JustGashLoot(net.neoforged.bus.api.IEventBus bus, net.neoforged.fml.ModContainer container) {

        bus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(SccBridge::initialize));
        ModConfiguration.register(bus, container);
        ModContent.register(bus); UiNetwork.register(bus); FilterNetwork.register(bus); ClientInit.register(bus); Protection.register(); TabletNetwork.register(bus); TabletEvents.register(); EnchantedIngredient.register(bus); CoreChestLoot.register(bus);
        if (Boolean.getBoolean("justgashloot.verification")) {
            try { Class.forName("net.gasharaujo.justgashloot.VerificationMod").getMethod("install").invoke(null); }
            catch (ReflectiveOperationException error) { throw new IllegalStateException("Verification sources are required for this development run", error); }
        }
    }
}
