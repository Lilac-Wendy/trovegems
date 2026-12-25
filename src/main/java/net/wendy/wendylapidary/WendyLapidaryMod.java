package net.wendy.wendylapidary;

import net.wendy.wendylapidary.client.ClientSetup;
import net.wendy.wendylapidary.event.GemEvents;
import net.wendy.wendylapidary.network.ModNetwork;
import net.wendy.wendylapidary.registry.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(WendyLapidaryMod.MODID)
public class WendyLapidaryMod {
    public static final String MODID = "wendylapidary";

    public WendyLapidaryMod(IEventBus modBus, ModContainer container) {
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