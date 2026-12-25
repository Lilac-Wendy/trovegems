package net.wendy.wendylapidary.client;

import net.wendy.wendylapidary.network.OpenLoadoutPayload;
import net.wendy.wendylapidary.registry.ModMenus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;


public final class ClientSetup {
    private ClientSetup() {}

    public static final KeyMapping OPEN_LOADOUT = new KeyMapping(
            "key.wendylapidary.open_loadout", GLFW.GLFW_KEY_G, "key.categories.wendylapidary");

    public static void init(IEventBus modBus) {
        modBus.addListener(ClientSetup::registerScreens);
        modBus.addListener(ClientSetup::registerKeys);
        NeoForge.EVENT_BUS.addListener(ClientSetup::onClientTick);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.GEM_LOADOUT.get(), GemLoadoutScreen::new);
        event.register(ModMenus.GEM_FORGE.get(), GemForgeScreen::new);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_LOADOUT);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_LOADOUT.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new OpenLoadoutPayload());
            }
        }
    }
}
