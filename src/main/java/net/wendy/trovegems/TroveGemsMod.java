package net.wendy.trovegems;

import net.wendy.trovegems.client.ClientSetup;
import net.wendy.trovegems.event.GemEvents;
import net.wendy.trovegems.network.ModNetwork;
import net.wendy.trovegems.registry.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(TroveGemsMod.MODID)
public class TroveGemsMod {
    public static final String MODID = "trovegems";

    public TroveGemsMod(IEventBus modBus, ModContainer container) {
        ModComponents.COMPONENTS.register(modBus);
        ModAttributes.ATTRIBUTES.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModLootFunctions.LOOT_FUNCTIONS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, GemConfig.SPEC);

        ModNetwork.init(modBus);
        modBus.addListener(ModAttributes::onAttributeModification);
        GemEvents.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(modBus);
        }
    }
}
