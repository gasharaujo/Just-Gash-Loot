package net.gasharaujo.justgashloot;
@net.minecraftforge.fml.common.Mod(JustGashLoot.MOD_ID)
public final class JustGashLoot {
    public static final String MOD_ID = "justgashloot";
    public JustGashLoot() {
        var bus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(SccBridge::initialize));
        ModConfiguration.register(bus);
        ModContent.register(bus); UiNetwork.register(bus); FilterNetwork.register(bus); ClientInit.register(bus); Protection.register(); TabletNetwork.register(bus); TabletEvents.register(); EnchantedIngredient.register(bus); CoreChestLoot.register(bus);
        if (Boolean.getBoolean("justgashloot.verification")) {
            try { Class.forName("net.gasharaujo.justgashloot.VerificationMod").getMethod("install").invoke(null); }
            catch (ReflectiveOperationException error) { throw new IllegalStateException("Verification sources are required for this development run", error); }
        }
    }
}
